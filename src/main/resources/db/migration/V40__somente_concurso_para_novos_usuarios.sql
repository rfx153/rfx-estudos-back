CREATE OR REPLACE FUNCTION public.criar_categorias_padrao_do_usuario()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO public.categorias (nome, ativo, cor, usuario_fk)
    VALUES ('CONCURSO', true, '#2563EB', NEW.id)
    ON CONFLICT DO NOTHING;

    RETURN NEW;
END;
$$;
