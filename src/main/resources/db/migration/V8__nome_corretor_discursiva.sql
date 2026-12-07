ALTER TABLE public.correcoes_discursivas
    ADD COLUMN nome_corretor VARCHAR(150);

UPDATE public.correcoes_discursivas
SET nome_corretor = 'Não informado'
WHERE nome_corretor IS NULL;

ALTER TABLE public.correcoes_discursivas
    ALTER COLUMN nome_corretor SET NOT NULL;
