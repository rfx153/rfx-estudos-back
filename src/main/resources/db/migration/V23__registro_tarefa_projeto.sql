INSERT INTO public.tipos_registro (nome, ativo, codigo)
VALUES ('Tarefa de projeto', true, 'TAREFA_PROJETO')
ON CONFLICT (nome) DO UPDATE
SET ativo = true,
    codigo = EXCLUDED.codigo;

ALTER TABLE public.registros
    ADD COLUMN planejamento_projeto_etapa_fk BIGINT,
    ADD COLUMN planejamento_tarefa_fk BIGINT;

ALTER TABLE public.registros
    ADD CONSTRAINT fk_registro_planejamento_projeto_etapa
        FOREIGN KEY (planejamento_projeto_etapa_fk)
        REFERENCES public.planejamento_etapas(id),
    ADD CONSTRAINT fk_registro_planejamento_tarefa
        FOREIGN KEY (planejamento_tarefa_fk)
        REFERENCES public.planejamento_tarefas(id);

CREATE INDEX idx_registros_planejamento_projeto_etapa
    ON public.registros(planejamento_projeto_etapa_fk);

CREATE INDEX idx_registros_planejamento_tarefa
    ON public.registros(planejamento_tarefa_fk);
