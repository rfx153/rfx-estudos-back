ALTER TABLE public.tarefas_diarias
    ALTER COLUMN categoria_fk DROP NOT NULL;

UPDATE public.tarefas_diarias
SET categoria_fk = NULL
WHERE titulo IS NOT NULL;

ALTER TABLE public.tarefas_diarias
    ADD CONSTRAINT ck_tarefas_diarias_categoria
        CHECK (
            (titulo IS NOT NULL AND categoria_fk IS NULL)
            OR (titulo IS NULL AND categoria_fk IS NOT NULL)
        );
