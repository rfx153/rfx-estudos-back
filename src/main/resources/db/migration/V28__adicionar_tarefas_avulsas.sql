ALTER TABLE public.tarefas_diarias
    ADD COLUMN titulo varchar(180),
    DROP CONSTRAINT ck_tarefas_diarias_destino,
    ADD CONSTRAINT ck_tarefas_diarias_titulo
        CHECK (titulo IS NULL OR btrim(titulo) <> ''),
    ADD CONSTRAINT ck_tarefas_diarias_destino
        CHECK (num_nonnulls(
            materia_fk,
            projeto_fk,
            material_fk,
            planejamento_grupo_materia_fk,
            titulo
        ) = 1);
