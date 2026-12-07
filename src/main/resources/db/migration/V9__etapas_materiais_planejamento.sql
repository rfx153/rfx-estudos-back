ALTER TABLE public.planejamento_materiais_estudo
    ADD COLUMN modo VARCHAR(20) NOT NULL DEFAULT 'APOIO',
    ADD CONSTRAINT ck_plan_materiais_modo
        CHECK (modo IN ('APOIO', 'DIRECIONADO'));

CREATE TABLE public.planejamento_material_etapas (
    id BIGSERIAL PRIMARY KEY,
    planejamento_material_estudo_fk BIGINT NOT NULL,
    nome VARCHAR(150) NOT NULL,
    ordem INTEGER NOT NULL,
    concluida BOOLEAN NOT NULL DEFAULT false,
    data_conclusao DATE,
    CONSTRAINT fk_plan_material_etapas_vinculo
        FOREIGN KEY (planejamento_material_estudo_fk)
        REFERENCES public.planejamento_materiais_estudo (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_plan_material_etapas_ordem CHECK (ordem > 0),
    CONSTRAINT ck_plan_material_etapas_conclusao
        CHECK (concluida = true OR data_conclusao IS NULL)
);

CREATE INDEX idx_plan_material_etapas_vinculo_ordem
    ON public.planejamento_material_etapas
       (planejamento_material_estudo_fk, ordem, id);
