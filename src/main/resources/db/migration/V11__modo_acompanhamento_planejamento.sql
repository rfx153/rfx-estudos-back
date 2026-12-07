ALTER TABLE public.planejamentos
    ADD COLUMN modo_acompanhamento VARCHAR(20) NOT NULL DEFAULT 'ASSUNTOS',
    ADD CONSTRAINT ck_planejamentos_modo_acompanhamento
        CHECK (modo_acompanhamento IN ('ASSUNTOS', 'MATERIAIS', 'HIBRIDO'));
