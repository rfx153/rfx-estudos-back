ALTER TABLE public.registros
    ADD COLUMN projeto_tarefa_fk bigint,
    ADD CONSTRAINT fk_registros_projeto_tarefa
        FOREIGN KEY (projeto_tarefa_fk) REFERENCES public.projeto_tarefas(id) ON DELETE SET NULL;

CREATE INDEX idx_registros_projeto_tarefa
    ON public.registros (projeto_tarefa_fk);
