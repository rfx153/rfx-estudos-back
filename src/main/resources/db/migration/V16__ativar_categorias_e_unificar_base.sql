ALTER TABLE public.categorias
    ADD COLUMN ativo boolean NOT NULL DEFAULT true;

-- Consolida BASE COMPUTAÇÃO em BASE sem perder os vínculos existentes.
DO $$
DECLARE
    base_id integer;
    origem_id integer;
BEGIN
    SELECT id INTO base_id
    FROM public.categorias
    WHERE lower(trim(nome)) = 'base'
    ORDER BY id
    LIMIT 1;

    IF base_id IS NULL THEN
        INSERT INTO public.categorias (nome, ativo)
        VALUES ('BASE', true)
        RETURNING id INTO base_id;
    END IF;

    FOR origem_id IN
        SELECT id
        FROM public.categorias
        WHERE lower(trim(nome)) IN ('base computação', 'base computacao')
          AND id <> base_id
    LOOP
        INSERT INTO public.materia_categorias (materia_id, categoria_id)
        SELECT materia_id, base_id
        FROM public.materia_categorias
        WHERE categoria_id = origem_id
        ON CONFLICT DO NOTHING;
        DELETE FROM public.materia_categorias WHERE categoria_id = origem_id;

        UPDATE public.registros SET categoria_fk = base_id WHERE categoria_fk = origem_id;
        UPDATE public.planejamentos SET categoria_fk = base_id WHERE categoria_fk = origem_id;
        UPDATE public.ciclos SET categoria_fk = base_id WHERE categoria_fk = origem_id;

        DELETE FROM public.metas_diarias origem
        WHERE origem.categoria_fk = origem_id
          AND EXISTS (
              SELECT 1 FROM public.metas_diarias destino
              WHERE destino.categoria_fk = base_id AND destino.data = origem.data
          );
        UPDATE public.metas_diarias SET categoria_fk = base_id WHERE categoria_fk = origem_id;

        DELETE FROM public.metas_semanais origem
        WHERE origem.categoria_fk = origem_id
          AND EXISTS (
              SELECT 1 FROM public.metas_semanais destino
              WHERE destino.categoria_fk = base_id
                AND destino.inicio_semana = origem.inicio_semana
          );
        UPDATE public.metas_semanais SET categoria_fk = base_id WHERE categoria_fk = origem_id;

        DELETE FROM public.metas_mensais origem
        WHERE origem.categoria_fk = origem_id
          AND EXISTS (
              SELECT 1 FROM public.metas_mensais destino
              WHERE destino.categoria_fk = base_id
                AND destino.mes_referencia = origem.mes_referencia
          );
        UPDATE public.metas_mensais SET categoria_fk = base_id WHERE categoria_fk = origem_id;

        DELETE FROM public.metas_materias origem
        WHERE origem.categoria_fk = origem_id
          AND EXISTS (
              SELECT 1 FROM public.metas_materias destino
              WHERE destino.categoria_fk = base_id
                AND destino.materia_fk = origem.materia_fk
          );
        UPDATE public.metas_materias SET categoria_fk = base_id WHERE categoria_fk = origem_id;

        DELETE FROM public.categorias WHERE id = origem_id;
    END LOOP;
END $$;

CREATE INDEX idx_categorias_ativo_nome
    ON public.categorias (ativo, nome);
