-- CicloItem é parte do ciclo e deve pertencer ao mesmo usuário do pai.
UPDATE public.ciclo_itens item
SET usuario_fk = ciclo.usuario_fk
FROM public.ciclos ciclo
WHERE ciclo.id = item.ciclo_fk
  AND item.usuario_fk IS DISTINCT FROM ciclo.usuario_fk;

-- Um histórico de ciclo nunca pode apontar para o registro de outro usuário.
-- A conclusão inconsistente é descartada para que o item volte a ficar pendente.
UPDATE public.ciclo_itens item
SET registro_conclusao_fk = NULL,
    concluido_em = NULL
FROM public.registros registro
WHERE registro.id = item.registro_conclusao_fk
  AND item.usuario_fk IS DISTINCT FROM registro.usuario_fk;

CREATE UNIQUE INDEX uk_ciclos_id_usuario
    ON public.ciclos(id, usuario_fk);

ALTER TABLE public.ciclo_itens
    DROP CONSTRAINT fk_ciclo_materias_ciclo,
    ADD CONSTRAINT fk_ciclo_itens_ciclo_usuario
        FOREIGN KEY (ciclo_fk, usuario_fk)
        REFERENCES public.ciclos(id, usuario_fk)
        ON DELETE CASCADE;

ALTER TABLE public.ciclo_itens
    DROP CONSTRAINT fk_ciclo_itens_registro_conclusao,
    ADD CONSTRAINT fk_ciclo_itens_registro_conclusao_usuario
        FOREIGN KEY (registro_conclusao_fk, usuario_fk)
        REFERENCES public.registros(id, usuario_fk)
        ON DELETE SET NULL (registro_conclusao_fk);

DO $$
BEGIN
    IF EXISTS (
        SELECT 1
        FROM public.ciclo_itens item
        JOIN public.ciclos ciclo ON ciclo.id = item.ciclo_fk
        WHERE item.usuario_fk IS DISTINCT FROM ciclo.usuario_fk
    ) OR EXISTS (
        SELECT 1
        FROM public.ciclo_itens item
        JOIN public.registros registro ON registro.id = item.registro_conclusao_fk
        WHERE item.usuario_fk IS DISTINCT FROM registro.usuario_fk
    ) THEN
        RAISE EXCEPTION 'Ainda existem itens de ciclo associados a outro usuario';
    END IF;
END
$$;
