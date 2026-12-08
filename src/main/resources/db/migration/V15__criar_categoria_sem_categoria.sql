-- GERAL e apenas uma visao agregada. Cadastros sem categoria explicita usam
-- esta categoria de sistema para continuarem filtraveis e contabilizaveis.
INSERT INTO public.categorias (nome)
SELECT 'SEM CATEGORIA'
WHERE NOT EXISTS (
    SELECT 1
    FROM public.categorias
    WHERE lower(trim(nome)) = 'sem categoria'
);
