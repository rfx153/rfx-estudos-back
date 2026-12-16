ALTER TABLE public.metas_semanais
    ADD COLUMN meta_questoes integer,
    ADD COLUMN meta_percentual_acertos integer,
    ALTER COLUMN meta_minutos DROP NOT NULL,
    DROP CONSTRAINT ck_metas_semanais_meta_minutos,
    ADD CONSTRAINT ck_metas_semanais_meta_minutos
        CHECK (meta_minutos IS NULL OR meta_minutos > 0),
    ADD CONSTRAINT ck_metas_semanais_meta_questoes
        CHECK (meta_questoes IS NULL OR meta_questoes > 0),
    ADD CONSTRAINT ck_metas_semanais_percentual_acertos
        CHECK (meta_percentual_acertos IS NULL OR meta_percentual_acertos BETWEEN 1 AND 100),
    ADD CONSTRAINT ck_metas_semanais_uma_meta
        CHECK (meta_minutos IS NOT NULL OR meta_questoes IS NOT NULL OR meta_percentual_acertos IS NOT NULL);

ALTER TABLE public.metas_mensais
    ADD COLUMN meta_questoes integer,
    ADD COLUMN meta_percentual_acertos integer,
    ALTER COLUMN meta_minutos DROP NOT NULL,
    DROP CONSTRAINT ck_metas_mensais_meta_minutos,
    ADD CONSTRAINT ck_metas_mensais_meta_minutos
        CHECK (meta_minutos IS NULL OR meta_minutos > 0),
    ADD CONSTRAINT ck_metas_mensais_meta_questoes
        CHECK (meta_questoes IS NULL OR meta_questoes > 0),
    ADD CONSTRAINT ck_metas_mensais_percentual_acertos
        CHECK (meta_percentual_acertos IS NULL OR meta_percentual_acertos BETWEEN 1 AND 100),
    ADD CONSTRAINT ck_metas_mensais_uma_meta
        CHECK (meta_minutos IS NOT NULL OR meta_questoes IS NOT NULL OR meta_percentual_acertos IS NOT NULL);
