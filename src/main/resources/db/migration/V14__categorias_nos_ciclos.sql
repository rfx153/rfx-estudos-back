-- Todo ciclo legado pertence ao perfil CONCURSO.
ALTER TABLE public.ciclos
    ADD COLUMN categoria_fk integer;

UPDATE public.ciclos
SET categoria_fk = (
    SELECT id
    FROM public.categorias
    WHERE lower(trim(nome)) = 'concurso'
    ORDER BY id
    LIMIT 1
)
WHERE categoria_fk IS NULL;

ALTER TABLE public.ciclos
    ALTER COLUMN categoria_fk SET NOT NULL,
    ADD CONSTRAINT fk_ciclos_categoria
        FOREIGN KEY (categoria_fk) REFERENCES public.categorias(id);

CREATE INDEX idx_ciclos_categoria_ativo_nome
    ON public.ciclos (categoria_fk, ativo, nome);
