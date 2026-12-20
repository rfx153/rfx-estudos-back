CREATE OR REPLACE FUNCTION public.criar_categorias_padrao_do_usuario()
RETURNS trigger
LANGUAGE plpgsql
AS $$
BEGIN
    INSERT INTO public.categorias (nome, ativo, cor, usuario_fk)
    VALUES
        ('CONCURSO', true, '#2563EB', NEW.id),
        ('TECNOLOGIA', true, '#047857', NEW.id),
        ('BASE', true, '#7C3AED', NEW.id),
        ('TRABALHO', true, '#B45309', NEW.id),
        ('SEM CATEGORIA', true, '#64748B', NEW.id)
    ON CONFLICT DO NOTHING;

    RETURN NEW;
END;
$$;

DROP TRIGGER IF EXISTS trg_criar_categorias_padrao_do_usuario ON public.usuarios;

CREATE TRIGGER trg_criar_categorias_padrao_do_usuario
AFTER INSERT ON public.usuarios
FOR EACH ROW
EXECUTE FUNCTION public.criar_categorias_padrao_do_usuario();

-- Também completa as categorias de contas que já existiam antes desta migração.
INSERT INTO public.categorias (nome, ativo, cor, usuario_fk)
SELECT padrao.nome, true, padrao.cor, usuario.id
FROM public.usuarios usuario
CROSS JOIN (VALUES
    ('CONCURSO', '#2563EB'),
    ('TECNOLOGIA', '#047857'),
    ('BASE', '#7C3AED'),
    ('TRABALHO', '#B45309'),
    ('SEM CATEGORIA', '#64748B')
) AS padrao(nome, cor)
WHERE NOT EXISTS (
    SELECT 1
    FROM public.categorias categoria
    WHERE categoria.usuario_fk = usuario.id
      AND lower(trim(categoria.nome)) = lower(trim(padrao.nome))
);
