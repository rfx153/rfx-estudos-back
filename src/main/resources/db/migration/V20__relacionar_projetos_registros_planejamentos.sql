CREATE TABLE public.projeto_planejamentos (
    projeto_fk bigint NOT NULL,
    planejamento_fk bigint NOT NULL,
    PRIMARY KEY (projeto_fk, planejamento_fk),
    CONSTRAINT fk_projeto_planejamentos_projeto FOREIGN KEY (projeto_fk) REFERENCES public.projetos(id) ON DELETE CASCADE,
    CONSTRAINT fk_projeto_planejamentos_planejamento FOREIGN KEY (planejamento_fk) REFERENCES public.planejamentos(id)
);

ALTER TABLE public.registros
    ADD COLUMN projeto_fk bigint,
    ADD COLUMN projeto_etapa_fk bigint,
    ADD CONSTRAINT fk_registros_projeto FOREIGN KEY (projeto_fk) REFERENCES public.projetos(id) ON DELETE SET NULL,
    ADD CONSTRAINT fk_registros_projeto_etapa FOREIGN KEY (projeto_etapa_fk) REFERENCES public.projeto_etapas(id) ON DELETE SET NULL;

CREATE INDEX idx_projeto_planejamentos_planejamento ON public.projeto_planejamentos (planejamento_fk);
CREATE INDEX idx_registros_projeto_data ON public.registros (projeto_fk, data_estudo DESC);
CREATE INDEX idx_registros_projeto_etapa ON public.registros (projeto_etapa_fk);
