UPDATE public.planejamento_material_etapas
SET data_conclusao = CURRENT_DATE
WHERE concluida = true
  AND data_conclusao IS NULL;

ALTER TABLE public.planejamento_material_etapas
    DROP CONSTRAINT ck_plan_material_etapas_conclusao,
    ADD CONSTRAINT ck_plan_material_etapas_conclusao
        CHECK (
            (concluida = true AND data_conclusao IS NOT NULL)
            OR (concluida = false AND data_conclusao IS NULL)
        );
