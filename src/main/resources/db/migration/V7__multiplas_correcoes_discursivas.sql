CREATE TABLE public.correcoes_discursivas (
    id BIGSERIAL PRIMARY KEY,
    registro_discursiva_fk BIGINT NOT NULL,
    nota_obtida NUMERIC(7, 2) NOT NULL,
    nota_maxima NUMERIC(7, 2) NOT NULL,
    feedback TEXT,
    ordem INTEGER NOT NULL,
    CONSTRAINT fk_correcoes_discursivas_registro
        FOREIGN KEY (registro_discursiva_fk)
        REFERENCES public.registros_discursivas (id)
        ON DELETE CASCADE,
    CONSTRAINT ck_correcoes_discursivas_notas
        CHECK (nota_obtida >= 0 AND nota_maxima > 0 AND nota_obtida <= nota_maxima),
    CONSTRAINT ck_correcoes_discursivas_ordem
        CHECK (ordem > 0),
    CONSTRAINT uk_correcoes_discursivas_ordem
        UNIQUE (registro_discursiva_fk, ordem)
);

INSERT INTO public.correcoes_discursivas (
    registro_discursiva_fk,
    nota_obtida,
    nota_maxima,
    feedback,
    ordem
)
SELECT id, nota_obtida, nota_maxima, feedback_correcao, 1
FROM public.registros_discursivas
WHERE nota_obtida IS NOT NULL
  AND nota_maxima IS NOT NULL;

CREATE INDEX idx_correcoes_discursivas_registro
    ON public.correcoes_discursivas (registro_discursiva_fk, ordem);
