ALTER TABLE public.questoes_discursivas
    ADD COLUMN planejamento_materia_fk BIGINT;

-- Preserva discursivas criadas enquanto a V4 ainda permitia uma matéria global
-- que não estivesse adicionada ao planejamento.
INSERT INTO public.planejamento_materias (
    planejamento_fk,
    materia_fk,
    peso,
    ordem
)
SELECT DISTINCT
    questao.planejamento_fk,
    questao.materia_fk,
    3,
    NULL::INTEGER
FROM public.questoes_discursivas questao
WHERE questao.materia_fk IS NOT NULL
  AND NOT EXISTS (
      SELECT 1
      FROM public.planejamento_materias materia_planejada
      WHERE materia_planejada.planejamento_fk = questao.planejamento_fk
        AND materia_planejada.materia_fk = questao.materia_fk
  );

UPDATE public.questoes_discursivas questao
SET planejamento_materia_fk = (
    SELECT materia.id
    FROM public.planejamento_materias materia
    WHERE materia.planejamento_fk = questao.planejamento_fk
      AND materia.materia_fk = questao.materia_fk
    ORDER BY materia.ordem NULLS LAST, materia.id
    LIMIT 1
)
WHERE questao.planejamento_materia_fk IS NULL;

-- Se alguma discursiva experimental da V4 não tinha matéria, cria a matéria
-- Discursiva somente para reclassificar esses dados legados.
INSERT INTO public.materias (nome, categorias, ativo)
SELECT 'Discursiva', NULL, true
WHERE EXISTS (
    SELECT 1
    FROM public.questoes_discursivas
    WHERE planejamento_materia_fk IS NULL
)
AND NOT EXISTS (
    SELECT 1
    FROM public.materias
    WHERE LOWER(nome) = 'discursiva'
);

UPDATE public.materias
SET ativo = true
WHERE LOWER(nome) = 'discursiva'
  AND EXISTS (
      SELECT 1
      FROM public.questoes_discursivas
      WHERE planejamento_materia_fk IS NULL
  );

WITH materia_discursiva AS (
    SELECT id
    FROM public.materias
    WHERE LOWER(nome) = 'discursiva'
    ORDER BY id
    LIMIT 1
)
INSERT INTO public.planejamento_materias (
    planejamento_fk,
    materia_fk,
    peso,
    ordem
)
SELECT DISTINCT
    questao.planejamento_fk,
    materia_discursiva.id,
    3,
    NULL::INTEGER
FROM public.questoes_discursivas questao
CROSS JOIN materia_discursiva
WHERE questao.planejamento_materia_fk IS NULL
  AND NOT EXISTS (
      SELECT 1
      FROM public.planejamento_materias materia_planejada
      WHERE materia_planejada.planejamento_fk = questao.planejamento_fk
        AND materia_planejada.materia_fk = materia_discursiva.id
  );

UPDATE public.questoes_discursivas questao
SET planejamento_materia_fk = (
    SELECT materia_planejada.id
    FROM public.planejamento_materias materia_planejada
    JOIN public.materias materia
      ON materia.id = materia_planejada.materia_fk
    WHERE materia_planejada.planejamento_fk = questao.planejamento_fk
      AND LOWER(materia.nome) = 'discursiva'
    ORDER BY materia_planejada.id
    LIMIT 1
)
WHERE questao.planejamento_materia_fk IS NULL;

ALTER TABLE public.questoes_discursivas
    ALTER COLUMN planejamento_materia_fk SET NOT NULL,
    ADD CONSTRAINT fk_questoes_discursivas_planejamento_materia
        FOREIGN KEY (planejamento_materia_fk)
        REFERENCES public.planejamento_materias (id)
        ON DELETE CASCADE;

CREATE INDEX idx_questoes_discursivas_planejamento_materia
    ON public.questoes_discursivas (planejamento_materia_fk, ordem, id);

DROP INDEX IF EXISTS public.idx_questoes_discursivas_planejamento_ordem;
DROP INDEX IF EXISTS public.idx_questoes_discursivas_materia;
DROP INDEX IF EXISTS public.idx_questoes_discursivas_assunto;

ALTER TABLE public.questoes_discursivas
    DROP CONSTRAINT IF EXISTS fk_questoes_discursivas_planejamento,
    DROP CONSTRAINT IF EXISTS fk_questoes_discursivas_materia,
    DROP CONSTRAINT IF EXISTS fk_questoes_discursivas_assunto,
    DROP CONSTRAINT IF EXISTS ck_questoes_discursivas_assunto_materia,
    DROP COLUMN planejamento_fk,
    DROP COLUMN materia_fk,
    DROP COLUMN assunto_fk,
    DROP COLUMN enunciado,
    DROP COLUMN fonte;
