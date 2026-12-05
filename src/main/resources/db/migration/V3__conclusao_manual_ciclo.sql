ALTER TABLE public.ciclo_itens
    ADD COLUMN concluido_em TIMESTAMP WITHOUT TIME ZONE;

UPDATE public.ciclo_itens item
SET concluido_em = registro.data_estudo::timestamp
    + COALESCE(registro.horario_inicio, TIME '00:00:00')
FROM public.registros registro
WHERE registro.id = item.registro_conclusao_fk;

CREATE INDEX idx_ciclo_itens_ultima_conclusao
    ON public.ciclo_itens (ciclo_fk, concluido_em DESC)
    WHERE concluido_em IS NOT NULL;
