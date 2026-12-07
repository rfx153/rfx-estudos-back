ALTER TABLE public.tipos_registro
    ADD COLUMN codigo VARCHAR(50);

UPDATE public.tipos_registro
SET codigo = CASE nome
    WHEN 'Assunto' THEN 'ASSUNTO'
    WHEN 'Questões' THEN 'QUESTOES'
    WHEN 'Resumo' THEN 'RESUMO'
    WHEN 'Simulado' THEN 'SIMULADO'
    WHEN 'Prova' THEN 'PROVA'
    ELSE codigo
END;

CREATE UNIQUE INDEX uk_tipos_registro_codigo
    ON public.tipos_registro (codigo)
    WHERE codigo IS NOT NULL;

INSERT INTO public.tipos_registro (nome, ativo, codigo)
VALUES ('Discursiva', true, 'DISCURSIVA')
ON CONFLICT (nome) DO UPDATE
SET ativo = true,
    codigo = 'DISCURSIVA';

CREATE TABLE public.questoes_discursivas (
    id BIGSERIAL PRIMARY KEY,
    planejamento_fk BIGINT NOT NULL,
    tema VARCHAR(200) NOT NULL,
    tipo VARCHAR(30) NOT NULL,
    enunciado TEXT,
    materia_fk BIGINT,
    assunto_fk BIGINT,
    nota_maxima NUMERIC(7, 2),
    fonte VARCHAR(200),
    ordem INTEGER,
    observacoes TEXT,
    ativa BOOLEAN NOT NULL DEFAULT true,
    CONSTRAINT fk_questoes_discursivas_planejamento
        FOREIGN KEY (planejamento_fk)
        REFERENCES public.planejamentos (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_questoes_discursivas_materia
        FOREIGN KEY (materia_fk)
        REFERENCES public.materias (id)
        ON DELETE SET NULL,
    CONSTRAINT fk_questoes_discursivas_assunto
        FOREIGN KEY (assunto_fk)
        REFERENCES public.assuntos (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_questoes_discursivas_tipo
        CHECK (tipo IN ('REDACAO', 'ESTUDO_DE_CASO', 'QUESTAO_ABERTA', 'PECA_PRATICA', 'OUTRO')),
    CONSTRAINT ck_questoes_discursivas_nota_maxima
        CHECK (nota_maxima IS NULL OR nota_maxima > 0),
    CONSTRAINT ck_questoes_discursivas_ordem
        CHECK (ordem IS NULL OR ordem > 0),
    CONSTRAINT ck_questoes_discursivas_assunto_materia
        CHECK (assunto_fk IS NULL OR materia_fk IS NOT NULL)
);

CREATE INDEX idx_questoes_discursivas_planejamento_ordem
    ON public.questoes_discursivas (planejamento_fk, ordem, id);
CREATE INDEX idx_questoes_discursivas_materia
    ON public.questoes_discursivas (materia_fk);
CREATE INDEX idx_questoes_discursivas_assunto
    ON public.questoes_discursivas (assunto_fk);

ALTER TABLE public.registros
    ALTER COLUMN materia_fk DROP NOT NULL,
    ALTER COLUMN assunto_fk DROP NOT NULL;

CREATE TABLE public.registros_discursivas (
    id BIGSERIAL PRIMARY KEY,
    registro_fk INTEGER NOT NULL UNIQUE,
    questao_discursiva_fk BIGINT,
    tipo VARCHAR(30) NOT NULL,
    tema VARCHAR(200) NOT NULL,
    nota_obtida NUMERIC(7, 2),
    nota_maxima NUMERIC(7, 2),
    feedback_correcao TEXT,
    CONSTRAINT fk_registros_discursivas_registro
        FOREIGN KEY (registro_fk)
        REFERENCES public.registros (id)
        ON DELETE CASCADE,
    CONSTRAINT fk_registros_discursivas_questao
        FOREIGN KEY (questao_discursiva_fk)
        REFERENCES public.questoes_discursivas (id)
        ON DELETE SET NULL,
    CONSTRAINT ck_registros_discursivas_tipo
        CHECK (tipo IN ('REDACAO', 'ESTUDO_DE_CASO', 'QUESTAO_ABERTA', 'PECA_PRATICA', 'OUTRO')),
    CONSTRAINT ck_registros_discursivas_notas
        CHECK (
            (nota_obtida IS NULL OR nota_obtida >= 0)
            AND (nota_maxima IS NULL OR nota_maxima > 0)
            AND (nota_obtida IS NULL OR nota_maxima IS NOT NULL)
            AND (nota_obtida IS NULL OR nota_obtida <= nota_maxima)
        )
);

CREATE INDEX idx_registros_discursivas_questao
    ON public.registros_discursivas (questao_discursiva_fk);
