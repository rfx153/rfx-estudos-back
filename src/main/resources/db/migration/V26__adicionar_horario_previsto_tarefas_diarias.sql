ALTER TABLE public.tarefas_diarias
    ADD COLUMN horario_previsto time;

CREATE INDEX idx_tarefas_diarias_data_horario
    ON public.tarefas_diarias (data, horario_previsto, id);
