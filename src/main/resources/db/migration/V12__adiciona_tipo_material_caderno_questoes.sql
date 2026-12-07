INSERT INTO public.tipos_material (nome)
SELECT 'Caderno de questões'
WHERE NOT EXISTS (
    SELECT 1
    FROM public.tipos_material existente
    WHERE lower(btrim(existente.nome)) = lower('Caderno de questões')
);
