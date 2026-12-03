#!/usr/bin/env bash

set -Eeuo pipefail

readonly SCRIPT_DIR="$(cd -- "$(dirname -- "${BASH_SOURCE[0]}")" && pwd)"
readonly PROJECT_ROOT="$(cd -- "${SCRIPT_DIR}/.." && pwd)"
readonly LOCAL_SERVICE="postgres"
readonly LOCAL_DATABASE="rfx_estudos"
readonly LOCAL_USER="rfx_estudos"

WORK_DIR=""
PRODUCTION_PASSWORD=""

cleanup() {
    unset PRODUCTION_PASSWORD

    if [[ -n "${WORK_DIR}" && -d "${WORK_DIR}" ]]; then
        rm -r -- "${WORK_DIR}"
    fi
}

fail() {
    printf 'Erro: %s\n' "$*" >&2
    exit 1
}

send_production_credentials() {
    printf '%s\n%s\n%s\n' \
        "${PRODUCTION_URL}" \
        "${PRODUCTION_USER}" \
        "${PRODUCTION_PASSWORD}"
}

production_psql() {
    local sql="$1"

    send_production_credentials | docker compose exec -T "${LOCAL_SERVICE}" \
        sh -eu -c '
            IFS= read -r database_url
            IFS= read -r database_user
            IFS= read -r database_password
            export PGPASSWORD="${database_password}"
            export PGCONNECT_TIMEOUT=15
            exec psql \
                --dbname="${database_url}" \
                --username="${database_user}" \
                --no-psqlrc \
                --set=ON_ERROR_STOP=1 \
                --tuples-only \
                --no-align \
                --command="$1"
        ' sh "${sql}"
}

production_pg_dump() {
    send_production_credentials | docker compose exec -T "${LOCAL_SERVICE}" \
        sh -eu -c '
            IFS= read -r database_url
            IFS= read -r database_user
            IFS= read -r database_password
            export PGPASSWORD="${database_password}"
            export PGCONNECT_TIMEOUT=15
            exec pg_dump \
                --dbname="${database_url}" \
                --username="${database_user}" \
                "$@"
        ' sh "$@"
}

truncate_local_application_tables() {
    docker compose exec -T "${LOCAL_SERVICE}" psql \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --no-psqlrc \
        --set=ON_ERROR_STOP=1 <<'SQL'
SET lock_timeout = '10s';

DO $$
DECLARE
    target_tables text;
BEGIN
    SELECT string_agg(format('%I.%I', schemaname, tablename), ', ')
      INTO target_tables
      FROM pg_tables
     WHERE schemaname = 'public'
       AND tablename <> 'flyway_schema_history';

    IF target_tables IS NOT NULL THEN
        EXECUTE 'TRUNCATE TABLE '
             || target_tables
             || ' RESTART IDENTITY CASCADE';
    END IF;
END;
$$;
SQL
}

restore_dump() {
    local dump_file="$1"

    docker compose exec -T "${LOCAL_SERVICE}" pg_restore \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --data-only \
        --no-owner \
        --no-privileges \
        --single-transaction \
        --exit-on-error \
        < "${dump_file}"
}

trap cleanup EXIT
umask 077

command -v docker >/dev/null 2>&1 || fail 'Docker não encontrado.'

cd -- "${PROJECT_ROOT}"

docker compose version </dev/null >/dev/null 2>&1 \
    || fail 'Docker Compose não está disponível.'

[[ -f compose.yaml ]] || fail 'compose.yaml não encontrado na raiz do projeto.'

printf 'Importação dos dados do Neon para o PostgreSQL local\n\n'
printf 'A URL pode ser informada como:\n'
printf '  ep-exemplo.neon.tech/neondb?sslmode=require\n'
printf '  jdbc:postgresql://ep-exemplo.neon.tech/neondb?sslmode=require\n'
printf '  postgresql://ep-exemplo.neon.tech/neondb?sslmode=require\n\n'

IFS= read -r -p 'URL do banco Neon: ' PRODUCTION_URL_INPUT
IFS= read -r -p 'Usuário do banco Neon: ' PRODUCTION_USER
IFS= read -r -s -p 'Senha do banco Neon: ' PRODUCTION_PASSWORD
printf '\n'

[[ -n "${PRODUCTION_URL_INPUT}" ]] || fail 'A URL é obrigatória.'
[[ -n "${PRODUCTION_USER}" ]] || fail 'O usuário é obrigatório.'
[[ -n "${PRODUCTION_PASSWORD}" ]] || fail 'A senha é obrigatória.'

case "${PRODUCTION_URL_INPUT}" in
    jdbc:postgresql://*)
        PRODUCTION_URL="${PRODUCTION_URL_INPUT#jdbc:}"
        ;;
    postgresql://* | postgres://*)
        PRODUCTION_URL="${PRODUCTION_URL_INPUT}"
        ;;
    *://*)
        fail 'O protocolo da URL não é PostgreSQL.'
        ;;
    *)
        PRODUCTION_URL="postgresql://${PRODUCTION_URL_INPUT#//}"
        ;;
esac

[[ "${PRODUCTION_URL}" != *'@'* ]] \
    || fail 'Informe usuário e senha separadamente; remova as credenciais da URL.'

printf '\nIniciando o PostgreSQL local...\n'
docker compose up -d "${LOCAL_SERVICE}" </dev/null

database_ready=false
for _attempt in {1..30}; do
    if docker compose exec -T "${LOCAL_SERVICE}" pg_isready \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" </dev/null >/dev/null 2>&1; then
        database_ready=true
        break
    fi

    sleep 2
done

[[ "${database_ready}" == true ]] \
    || fail 'O PostgreSQL local não ficou disponível em 60 segundos.'

flyway_present="$(
    docker compose exec -T "${LOCAL_SERVICE}" psql \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --no-psqlrc \
        --tuples-only \
        --no-align \
        --command="SELECT to_regclass('public.flyway_schema_history') IS NOT NULL;" \
        </dev/null
)"

[[ "${flyway_present}" == t ]] \
    || fail 'O schema local ainda não foi criado. Execute "bash mvnw spring-boot:run" uma vez e tente novamente.'

printf 'Validando a conexão com o Neon...\n'
production_version="$(production_psql 'SHOW server_version')"
local_version="$(
    docker compose exec -T "${LOCAL_SERVICE}" psql \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --no-psqlrc \
        --tuples-only \
        --no-align \
        --command='SHOW server_version' \
        </dev/null
)"

production_major="${production_version%%.*}"
local_major="${local_version%%.*}"

[[ "${production_major}" =~ ^[0-9]+$ ]] \
    || fail "Não foi possível identificar a versão do Neon: ${production_version}"
[[ "${local_major}" =~ ^[0-9]+$ ]] \
    || fail "Não foi possível identificar a versão local: ${local_version}"

if (( production_major > local_major )); then
    fail "O Neon usa PostgreSQL ${production_version}, mas o cliente local é ${local_version}. Atualize a imagem do PostgreSQL antes de importar."
fi

production_tables_output="$(
    production_psql \
        "SELECT schemaname || '.' || tablename
           FROM pg_tables
          WHERE schemaname = 'public'
            AND tablename <> 'flyway_schema_history'
          ORDER BY schemaname, tablename;"
)"

local_tables_output="$(
    docker compose exec -T "${LOCAL_SERVICE}" psql \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --no-psqlrc \
        --tuples-only \
        --no-align \
        --command="
            SELECT schemaname || '.' || tablename
              FROM pg_tables
             WHERE schemaname = 'public'
               AND tablename <> 'flyway_schema_history'
             ORDER BY schemaname, tablename;
        " \
        </dev/null
)"

production_sequences_output="$(
    production_psql \
        "SELECT schemaname || '.' || sequencename
           FROM pg_sequences
          WHERE schemaname = 'public'
          ORDER BY schemaname, sequencename;"
)"

local_sequences_output="$(
    docker compose exec -T "${LOCAL_SERVICE}" psql \
        --username="${LOCAL_USER}" \
        --dbname="${LOCAL_DATABASE}" \
        --no-psqlrc \
        --tuples-only \
        --no-align \
        --command="
            SELECT schemaname || '.' || sequencename
              FROM pg_sequences
             WHERE schemaname = 'public'
             ORDER BY schemaname, sequencename;
        " \
        </dev/null
)"

[[ -n "${production_tables_output}" ]] \
    || fail 'Nenhuma tabela foi encontrada no schema public do Neon.'
[[ -n "${local_tables_output}" ]] \
    || fail 'Nenhuma tabela de aplicação foi encontrada no banco local.'

mapfile -t PRODUCTION_TABLES <<< "${production_tables_output}"
mapfile -t LOCAL_TABLES <<< "${local_tables_output}"
mapfile -t PRODUCTION_SEQUENCES <<< "${production_sequences_output}"
mapfile -t LOCAL_SEQUENCES <<< "${local_sequences_output}"

declare -A PRODUCTION_TABLE_SET=()
declare -A LOCAL_TABLE_SET=()
declare -A PRODUCTION_SEQUENCE_SET=()
declare -A LOCAL_SEQUENCE_SET=()
declare -a EXTRA_PRODUCTION_TABLES=()
declare -a MISSING_PRODUCTION_TABLES=()
declare -a EXTRA_PRODUCTION_SEQUENCES=()
declare -a MISSING_PRODUCTION_SEQUENCES=()

for table_name in "${PRODUCTION_TABLES[@]}"; do
    PRODUCTION_TABLE_SET["${table_name}"]=1
done

for sequence_name in "${PRODUCTION_SEQUENCES[@]}"; do
    PRODUCTION_SEQUENCE_SET["${sequence_name}"]=1
done

for sequence_name in "${LOCAL_SEQUENCES[@]}"; do
    LOCAL_SEQUENCE_SET["${sequence_name}"]=1

    if [[ -z "${PRODUCTION_SEQUENCE_SET[${sequence_name}]+present}" ]]; then
        MISSING_PRODUCTION_SEQUENCES+=("${sequence_name}")
    fi
done

for sequence_name in "${PRODUCTION_SEQUENCES[@]}"; do
    if [[ -z "${LOCAL_SEQUENCE_SET[${sequence_name}]+present}" ]]; then
        EXTRA_PRODUCTION_SEQUENCES+=("${sequence_name}")
    fi
done

for table_name in "${LOCAL_TABLES[@]}"; do
    LOCAL_TABLE_SET["${table_name}"]=1

    if [[ -z "${PRODUCTION_TABLE_SET[${table_name}]+present}" ]]; then
        MISSING_PRODUCTION_TABLES+=("${table_name}")
    fi
done

for table_name in "${PRODUCTION_TABLES[@]}"; do
    if [[ -z "${LOCAL_TABLE_SET[${table_name}]+present}" ]]; then
        EXTRA_PRODUCTION_TABLES+=("${table_name}")
    fi
done

if (( ${#MISSING_PRODUCTION_TABLES[@]} > 0 )); then
    printf 'O Neon não possui as seguintes tabelas exigidas pelo schema local:\n' >&2
    printf '  - %s\n' "${MISSING_PRODUCTION_TABLES[@]}" >&2
    fail 'Os schemas são incompatíveis; a importação foi interrompida antes de alterar o banco local.'
fi

if (( ${#MISSING_PRODUCTION_SEQUENCES[@]} > 0 )); then
    printf 'O Neon não possui as seguintes sequências exigidas pelo schema local:\n' >&2
    printf '  - %s\n' "${MISSING_PRODUCTION_SEQUENCES[@]}" >&2
    fail 'Os schemas são incompatíveis; a importação foi interrompida antes de alterar o banco local.'
fi

if (( ${#EXTRA_PRODUCTION_TABLES[@]} > 0 )); then
    printf 'As seguintes tabelas extras do Neon não pertencem ao schema local e serão ignoradas:\n'
    printf '  - %s\n' "${EXTRA_PRODUCTION_TABLES[@]}"
fi

if (( ${#EXTRA_PRODUCTION_SEQUENCES[@]} > 0 )); then
    printf 'As seguintes sequências extras do Neon serão ignoradas:\n'
    printf '  - %s\n' "${EXTRA_PRODUCTION_SEQUENCES[@]}"
fi

readonly BACKUP_DIRECTORY="/tmp/rfx-estudos-backups"
readonly TIMESTAMP="$(date +%Y%m%d-%H%M%S)"
readonly LOCAL_BACKUP="${BACKUP_DIRECTORY}/local-antes-do-neon-${TIMESTAMP}.dump"

mkdir -p -- "${BACKUP_DIRECTORY}"
chmod 700 -- "${BACKUP_DIRECTORY}"
WORK_DIR="$(mktemp -d /tmp/rfx-estudos-import-XXXXXX)"
readonly PRODUCTION_DUMP="${WORK_DIR}/neon-production.dump"

printf 'Criando backup dos dados locais...\n'
docker compose exec -T "${LOCAL_SERVICE}" pg_dump \
    --username="${LOCAL_USER}" \
    --dbname="${LOCAL_DATABASE}" \
    --format=custom \
    --data-only \
    --schema=public \
    --exclude-table=public.flyway_schema_history \
    --no-owner \
    --no-privileges \
    </dev/null \
    > "${LOCAL_BACKUP}"

docker compose exec -T "${LOCAL_SERVICE}" pg_restore \
    --list < "${LOCAL_BACKUP}" >/dev/null

printf 'Exportando os dados do Neon...\n'
production_dump_options=(
    --format=custom \
    --data-only \
    --schema=public \
    --exclude-table=public.flyway_schema_history \
    --no-owner \
    --no-privileges \
)

for table_name in "${EXTRA_PRODUCTION_TABLES[@]}"; do
    production_dump_options+=(--exclude-table="${table_name}")
done


for sequence_name in "${EXTRA_PRODUCTION_SEQUENCES[@]}"; do
    production_dump_options+=(--exclude-table="${sequence_name}")
done

production_pg_dump "${production_dump_options[@]}" > "${PRODUCTION_DUMP}"

docker compose exec -T "${LOCAL_SERVICE}" pg_restore \
    --list < "${PRODUCTION_DUMP}" >/dev/null

printf '\nVersão do Neon: %s\n' "${production_version}"
printf 'Versão local: %s\n' "${local_version}"
printf 'Tabelas de aplicação que serão importadas: %s\n' "${#LOCAL_TABLES[@]}"
printf 'Tabelas extras do Neon ignoradas: %s\n' "${#EXTRA_PRODUCTION_TABLES[@]}"
printf 'Sequências extras do Neon ignoradas: %s\n' "${#EXTRA_PRODUCTION_SEQUENCES[@]}"
printf 'Backup local: %s\n\n' "${LOCAL_BACKUP}"
printf 'A próxima etapa apagará somente os dados de aplicação do banco Docker local.\n'
IFS= read -r -p 'Digite IMPORTAR para continuar: ' confirmation

if [[ "${confirmation}" != IMPORTAR ]]; then
    printf 'Importação cancelada. Nenhum dado local foi alterado.\n'
    exit 0
fi

printf 'Limpando os dados de aplicação do banco local...\n'
truncate_local_application_tables

printf 'Restaurando os dados do Neon...\n'
if ! restore_dump "${PRODUCTION_DUMP}"; then
    printf 'A importação falhou. Restaurando automaticamente o backup local...\n' >&2
    truncate_local_application_tables

    if restore_dump "${LOCAL_BACKUP}"; then
        printf 'O backup local foi restaurado com sucesso.\n' >&2
    else
        printf 'Falha também ao restaurar o backup local: %s\n' "${LOCAL_BACKUP}" >&2
    fi

    exit 1
fi

printf '\nImportação concluída com sucesso.\n'
docker compose exec -T "${LOCAL_SERVICE}" psql \
    --username="${LOCAL_USER}" \
    --dbname="${LOCAL_DATABASE}" \
    --no-psqlrc \
    --command="
        SELECT 'materias' AS tabela, count(*) FROM public.materias
        UNION ALL
        SELECT 'registros', count(*) FROM public.registros
        UNION ALL
        SELECT 'planejamentos', count(*) FROM public.planejamentos
        ORDER BY tabela;
    " \
    </dev/null

printf '\nO dump temporário de produção foi removido.\n'
printf 'O backup anterior continua disponível em: %s\n' "${LOCAL_BACKUP}"
