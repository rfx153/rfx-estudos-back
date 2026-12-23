# RFX Estudos — Backend

Backend Spring Boot com PostgreSQL local executado pelo Docker Compose e migrações de banco gerenciadas pelo Flyway.

## Pré-requisitos

- Java 17;
- Git;
- Docker com Docker Compose.

No Windows com WSL2, o Docker Desktop deve estar aberto e com a integração da distribuição Linux habilitada.

## Primeira execução

Clone o repositório, acesse a branch de desenvolvimento e entre na pasta do projeto:

```bash
git clone <url-do-repositorio>
cd rfx-estudos-back
git checkout develop
```

Crie o arquivo local de variáveis de ambiente:

```bash
cp .env.example .env
```

Inicie o PostgreSQL:

```bash
docker compose up -d
```

Confirme que o banco está saudável:

```bash
docker compose ps
```

O serviço `postgres` deve aparecer como `healthy`.

Inicie o backend:

```bash
bash mvnw spring-boot:run
```

Na primeira inicialização, o Flyway executa automaticamente a migration `V1__estrutura_inicial.sql` e cria as tabelas no banco vazio. Nas inicializações seguintes, ele apenas valida se o banco está atualizado.

Os logs devem indicar:

```text
The following 1 profile is active: "dev"
Current version of schema "public": 1
Schema "public" is up to date
```

Para verificar o backend:

```bash
curl -i http://localhost:8080/api/ping
```

O endpoint deve responder com o status HTTP `204`.

O acesso aos endpoints, com exceção de `/api/ping`, exige autenticação. O
frontend envia HTTP Basic somente no login; depois disso, usa uma sessão em
cookie `HttpOnly` e um token CSRF, sem salvar a senha no navegador. Clientes de
API e comandos `curl` podem continuar usando HTTP Basic diretamente. Na
primeira execução com a tabela `usuarios` vazia, configure
`RFX_BOOTSTRAP_USERNAME`, `RFX_BOOTSTRAP_PASSWORD` e `RFX_BOOTSTRAP_NAME`. O
backend cria um administrador e salva somente o hash BCrypt da senha. Depois
disso, as variáveis de bootstrap podem ser removidas. Alterá-las não troca a
senha de um usuário existente.

Os usuários seguintes são cadastrados pelo administrador, sem alterar as
variáveis de bootstrap. Com o backend já atualizado e autenticando como ADMIN:

```bash
curl --user rfx \
  --request POST https://SEU_BACKEND/api/admin/usuarios \
  --header 'Content-Type: application/json' \
  --data '{"username":"maria","nome":"Maria","password":"troque-por-uma-senha-forte"}'
```

O `curl` solicitará a senha do administrador. A conta nova recebe o papel
`USER` e somente a categoria inicial `CONCURSO`. Dados como categorias, matérias,
planejamentos, registros e projetos ficam separados por usuário. Para listar
as contas existentes, o administrador pode consultar `GET /api/admin/usuarios`.

Para facilitar o primeiro deploy da migração, `RFX_AUTH_USERNAME` e
`RFX_AUTH_PASSWORD` ainda são aceitas como fallback das variáveis de bootstrap.
Em produção, o acesso deve sempre usar HTTPS e o health check da hospedagem deve
apontar para `/api/ping`.

Para desligar o login temporariamente, defina `RFX_AUTH_ENABLED=false`. No
front-end, mantenha `authEnabled` habilitado nos dois arquivos de ambiente.

No perfil local, a origem do front-end é `http://localhost:4200` por padrão.
Se o Angular estiver usando outra porta, ajuste `FRONTEND_LOCAL_URL` no `.env`.

## Execuções seguintes

Depois da primeira configuração, normalmente bastam estes comandos:

```bash
docker compose up -d
bash mvnw spring-boot:run
```

O backend também pode ser iniciado pela IDE executando `rfx_estudos.app.AppApplication`. Nesse caso, configure o diretório de trabalho como a raiz do repositório para que o arquivo `.env` seja encontrado.

## Parar o ambiente

Interrompa o backend com `Ctrl+C`.

Para parar o PostgreSQL:

```bash
docker compose down
```

O volume nomeado preserva os dados para a próxima execução.

Não use o comando abaixo se quiser manter o banco local:

```bash
docker compose down -v
```

A opção `-v` remove o volume e apaga todos os dados locais. Na próxima subida, o Flyway criará novamente uma estrutura vazia.

## Configuração de desenvolvimento

O arquivo `.env` não é versionado. O modelo versionado está em `.env.example` e configura:

```text
SPRING_PROFILES_ACTIVE=dev
SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/rfx_estudos
SPRING_DATASOURCE_USERNAME=rfx_estudos
SPRING_DATASOURCE_PASSWORD=rfx_estudos
SPRING_FLYWAY_ENABLED=true
RFX_AUTH_ENABLED=true
RFX_BOOTSTRAP_USERNAME=rfx
RFX_BOOTSTRAP_PASSWORD=troque-por-uma-senha-forte
RFX_BOOTSTRAP_NAME=Administrador
FRONTEND_LOCAL_URL=http://localhost:4200
```

O banco executado pelo Compose usa:

```text
Banco: rfx_estudos
Usuário: rfx_estudos
Porta: 5432
```

## Copiar os dados do Neon para o banco local

O script abaixo solicita separadamente a URL, o usuário e a senha do Neon. A
senha não é exibida no terminal. Antes da importação, o script cria um backup
dos dados locais em `/tmp/rfx-estudos-backups` e pede uma confirmação explícita.

```bash
./scripts/importar-neon-para-local.sh
```

A URL pode ser copiada no formato JDBC usado pelo Spring, no formato PostgreSQL
ou somente como host, banco e parâmetros. Por exemplo:

```text
ep-exemplo.neon.tech/neondb?sslmode=require
jdbc:postgresql://ep-exemplo.neon.tech/neondb?sslmode=require
postgresql://ep-exemplo.neon.tech/neondb?sslmode=require
```

O script importa somente os dados do schema `public`. A estrutura continua
sendo administrada pelas migrations locais, e a tabela `flyway_schema_history`
é preservada. Tabelas e sequências extras do Neon que não existem no schema
local, como `playing_with_neon` e `playing_with_neon_id_seq`, são informadas e
ignoradas.

## Migrações

As migrations ficam em:

```text
src/main/resources/db/migration
```

A migration `V1__estrutura_inicial.sql` não deve ser alterada depois de aplicada. Toda mudança futura de estrutura deve ser adicionada em um novo arquivo:

```text
V2__descricao_da_alteracao.sql
V3__outra_alteracao.sql
```

A cópia manual dos dados da aplicação em produção existe somente no volume desta máquina. Em uma instalação nova, o Flyway cria a estrutura e os dados de referência iniciais, mas não copia dados da produção.
