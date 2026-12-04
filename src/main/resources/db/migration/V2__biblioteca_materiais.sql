BEGIN;

-- O cadastro legado ja representa os tipos da nova biblioteca.
ALTER TABLE public.material_tipos RENAME TO tipos_material;
ALTER SEQUENCE public.material_tipos_id_seq RENAME TO tipos_material_id_seq;
ALTER TABLE public.tipos_material
    RENAME CONSTRAINT material_tipos_pkey TO tipos_material_pkey;

UPDATE public.tipos_material
SET nome = 'Documentação técnica'
WHERE lower(btrim(nome)) = 'documentação';

INSERT INTO public.tipos_material (nome)
SELECT tipo.nome
FROM (VALUES
    ('Livro'),
    ('Site'),
    ('Vídeo'),
    ('Curso'),
    ('PDF'),
    ('Artigo científico'),
    ('Documentação técnica')
) AS tipo(nome)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.tipos_material existente
    WHERE lower(btrim(existente.nome)) = lower(tipo.nome)
);

CREATE UNIQUE INDEX uk_tipos_material_nome_normalizado
    ON public.tipos_material (lower(btrim(nome)));

-- MaterialGuia ja possui a semantica de uma fonte identificavel de estudo.
ALTER TABLE public.materiais_guia RENAME TO materiais;
ALTER SEQUENCE public.ciclos_estudo_id_seq RENAME TO materiais_id_seq;
ALTER TABLE public.materiais
    RENAME CONSTRAINT materiais_guia_pkey TO materiais_pkey;
ALTER TABLE public.materiais
    RENAME CONSTRAINT uk_materiais_guia_nome TO uk_materiais_nome;
ALTER TABLE public.materiais
    DROP CONSTRAINT uk_materiais_nome;
ALTER INDEX public.idx_materiais_guia_ativo_nome RENAME TO idx_materiais_ativo_nome;

ALTER TABLE public.materiais
    ALTER COLUMN nome TYPE VARCHAR(255),
    ADD COLUMN tipo_material_fk INTEGER,
    ADD COLUMN link TEXT,
    ADD COLUMN descricao TEXT,
    ADD COLUMN data_cadastro TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP;

ALTER TABLE public.materiais
    ADD CONSTRAINT fk_materiais_tipo
    FOREIGN KEY (tipo_material_fk)
    REFERENCES public.tipos_material (id)
    ON DELETE RESTRICT;

CREATE INDEX idx_materiais_tipo_ativo_nome
    ON public.materiais (tipo_material_fk, ativo, nome);
CREATE INDEX idx_materiais_nome_normalizado
    ON public.materiais (lower(btrim(nome)));

-- Preserva diretamente as referencias aos materiais-guia ja utilizadas.
ALTER TABLE public.registros
    RENAME COLUMN material_guia_fk TO material_fk;
ALTER TABLE public.registros
    RENAME CONSTRAINT fk_registros_material_guia TO fk_registros_material;
ALTER INDEX public.idx_registros_material_guia_data RENAME TO idx_registros_material_data;

-- Converte nomes legados em materiais somente quando o registro ainda nao possui
-- uma referencia identificavel. Colunas legadas permanecem para auditoria.
INSERT INTO public.materiais (tipo_material_fk, nome, ativo, data_cadastro)
SELECT
    registro.material_tipo_fk,
    min(btrim(registro.material_nome)),
    TRUE,
    min(registro.data_estudo)::timestamp
FROM public.registros registro
WHERE registro.material_fk IS NULL
  AND nullif(btrim(registro.material_nome), '') IS NOT NULL
GROUP BY registro.material_tipo_fk, lower(btrim(registro.material_nome));

UPDATE public.registros registro
SET material_fk = (
    SELECT material.id
    FROM public.materiais material
    WHERE material.tipo_material_fk IS NOT DISTINCT FROM registro.material_tipo_fk
      AND lower(btrim(material.nome)) = lower(btrim(registro.material_nome))
    ORDER BY material.id
    LIMIT 1
)
WHERE registro.material_fk IS NULL
  AND nullif(btrim(registro.material_nome), '') IS NOT NULL;

-- Guarda a ocorrencia exata da materia e do assunto no planejamento.
ALTER TABLE public.registros
    ADD COLUMN planejamento_materia_fk BIGINT,
    ADD COLUMN planejamento_grupo_assunto_item_fk BIGINT;

ALTER TABLE public.registros
    ADD CONSTRAINT fk_registros_planejamento_materia
        FOREIGN KEY (planejamento_materia_fk)
        REFERENCES public.planejamento_materias (id)
        ON DELETE SET NULL,
    ADD CONSTRAINT fk_registros_planejamento_assunto_item
        FOREIGN KEY (planejamento_grupo_assunto_item_fk)
        REFERENCES public.planejamento_grupo_assunto_itens (id)
        ON DELETE SET NULL;

CREATE INDEX idx_registros_planejamento_materia
    ON public.registros (planejamento_materia_fk, data_estudo DESC);
CREATE INDEX idx_registros_planejamento_assunto_item
    ON public.registros (planejamento_grupo_assunto_item_fk, data_estudo DESC);

-- A etapa fornece o contexto exato para a maior parte do historico.
UPDATE public.registros registro
SET planejamento_grupo_assunto_item_fk = item.id,
    planejamento_materia_fk = grupo.planejamento_materia_fk
FROM public.planejamento_item_etapas etapa
JOIN public.planejamento_grupo_assunto_itens item
  ON item.id = etapa.planejamento_grupo_assunto_item_fk
JOIN public.planejamento_grupos_assuntos grupo
  ON grupo.id = item.planejamento_grupo_assunto_fk
WHERE etapa.id = registro.planejamento_etapa_fk;

-- Sem etapa, preenche apenas quando existe uma unica ocorrencia compativel.
WITH materias_candidatas AS (
    SELECT registro.id AS registro_id, min(materia.id) AS planejamento_materia_id
    FROM public.registros registro
    JOIN public.planejamento_materias materia
      ON materia.planejamento_fk = registro.planejamento_fk
     AND materia.materia_fk = registro.materia_fk
    WHERE registro.planejamento_fk IS NOT NULL
      AND registro.planejamento_materia_fk IS NULL
    GROUP BY registro.id
    HAVING count(*) = 1
)
UPDATE public.registros registro
SET planejamento_materia_fk = candidato.planejamento_materia_id
FROM materias_candidatas candidato
WHERE candidato.registro_id = registro.id;

WITH itens_candidatos AS (
    SELECT registro.id AS registro_id, min(item.id) AS item_id
    FROM public.registros registro
    JOIN public.planejamento_grupos_assuntos grupo
      ON grupo.planejamento_materia_fk = registro.planejamento_materia_fk
    JOIN public.planejamento_grupo_assunto_itens item
      ON item.planejamento_grupo_assunto_fk = grupo.id
     AND item.assunto_fk = registro.assunto_fk
    WHERE registro.planejamento_grupo_assunto_item_fk IS NULL
    GROUP BY registro.id
    HAVING count(*) = 1
)
UPDATE public.registros registro
SET planejamento_grupo_assunto_item_fk = candidato.item_id
FROM itens_candidatos candidato
WHERE candidato.registro_id = registro.id;

CREATE TABLE public.planejamento_materiais_estudo (
    id BIGSERIAL PRIMARY KEY,
    material_fk BIGINT NOT NULL,
    planejamento_materia_fk BIGINT,
    planejamento_grupo_assunto_item_fk BIGINT,
    data_vinculo TIMESTAMP WITHOUT TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,

    CONSTRAINT fk_plan_materiais_material
        FOREIGN KEY (material_fk)
        REFERENCES public.materiais (id)
        ON DELETE RESTRICT,
    CONSTRAINT fk_plan_materiais_materia
        FOREIGN KEY (planejamento_materia_fk)
        REFERENCES public.planejamento_materias (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_plan_materiais_assunto_item
        FOREIGN KEY (planejamento_grupo_assunto_item_fk)
        REFERENCES public.planejamento_grupo_assunto_itens (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_plan_materiais_destino
        CHECK (num_nonnulls(
            planejamento_materia_fk,
            planejamento_grupo_assunto_item_fk
        ) = 1)
);

CREATE UNIQUE INDEX uk_plan_materiais_materia_material
    ON public.planejamento_materiais_estudo (planejamento_materia_fk, material_fk)
    WHERE planejamento_materia_fk IS NOT NULL;

CREATE UNIQUE INDEX uk_plan_materiais_assunto_material
    ON public.planejamento_materiais_estudo
       (planejamento_grupo_assunto_item_fk, material_fk)
    WHERE planejamento_grupo_assunto_item_fk IS NOT NULL;

CREATE INDEX idx_plan_materiais_material
    ON public.planejamento_materiais_estudo (material_fk);

COMMIT;
