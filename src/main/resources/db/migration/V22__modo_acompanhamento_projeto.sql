ALTER TABLE public.planejamentos
    DROP CONSTRAINT ck_planejamentos_modo_acompanhamento;

ALTER TABLE public.planejamentos
    ADD CONSTRAINT ck_planejamentos_modo_acompanhamento
        CHECK (modo_acompanhamento IN ('ASSUNTOS', 'MATERIAIS', 'HIBRIDO', 'PROJETO'));
