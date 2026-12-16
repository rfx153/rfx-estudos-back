ALTER TABLE public.metas_diarias
    ADD COLUMN meta_questoes integer,
    ADD COLUMN meta_percentual_acertos integer;

ALTER TABLE public.metas_diarias
    ALTER COLUMN meta_minutos DROP NOT NULL;

ALTER TABLE public.metas_diarias
    DROP CONSTRAINT ck_metas_diarias_meta_minutos,
    ADD CONSTRAINT ck_metas_diarias_meta_minutos
        CHECK (meta_minutos IS NULL OR meta_minutos > 0),
    ADD CONSTRAINT ck_metas_diarias_meta_questoes
        CHECK (meta_questoes IS NULL OR meta_questoes > 0),
    ADD CONSTRAINT ck_metas_diarias_percentual_acertos
        CHECK (meta_percentual_acertos IS NULL OR meta_percentual_acertos BETWEEN 1 AND 100),
    ADD CONSTRAINT ck_metas_diarias_uma_meta
        CHECK (meta_minutos IS NOT NULL OR meta_questoes IS NOT NULL OR meta_percentual_acertos IS NOT NULL);
