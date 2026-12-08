ALTER TABLE public.categorias
    ADD COLUMN cor varchar(7) NOT NULL DEFAULT '#64748B';

UPDATE public.categorias
SET cor = CASE lower(trim(nome))
    WHEN 'concurso' THEN '#2563EB'
    WHEN 'base' THEN '#7C3AED'
    WHEN 'tecnologia' THEN '#047857'
    WHEN 'trabalho' THEN '#B45309'
    WHEN 'sem categoria' THEN '#64748B'
    ELSE cor
END;

ALTER TABLE public.categorias
    ADD CONSTRAINT ck_categorias_cor_hex
        CHECK (cor ~ '^#[0-9A-Fa-f]{6}$');
