ALTER TABLE public.registros
    ADD COLUMN planejamento_material_estudo_fk BIGINT,
    ADD COLUMN planejamento_material_etapa_fk BIGINT,
    ADD CONSTRAINT fk_registros_planejamento_material
        FOREIGN KEY (planejamento_material_estudo_fk)
        REFERENCES public.planejamento_materiais_estudo (id)
        ON DELETE SET NULL,
    ADD CONSTRAINT fk_registros_planejamento_material_etapa
        FOREIGN KEY (planejamento_material_etapa_fk)
        REFERENCES public.planejamento_material_etapas (id)
        ON DELETE SET NULL;

CREATE INDEX idx_registros_planejamento_material
    ON public.registros (planejamento_material_estudo_fk);

CREATE INDEX idx_registros_planejamento_material_etapa
    ON public.registros (planejamento_material_etapa_fk);
