ALTER TABLE public.planejamento_materiais_estudo
    ADD COLUMN planejamento_fk BIGINT;

ALTER TABLE public.planejamento_materiais_estudo
    DROP CONSTRAINT ck_plan_materiais_destino,
    ADD CONSTRAINT fk_plan_materiais_planejamento
        FOREIGN KEY (planejamento_fk)
        REFERENCES public.planejamentos (id)
        ON DELETE CASCADE,
    ADD CONSTRAINT ck_plan_materiais_destino
        CHECK (num_nonnulls(
            planejamento_fk,
            planejamento_materia_fk,
            planejamento_grupo_assunto_item_fk
        ) = 1);

CREATE UNIQUE INDEX uk_plan_materiais_planejamento_material
    ON public.planejamento_materiais_estudo (planejamento_fk, material_fk)
    WHERE planejamento_fk IS NOT NULL;
