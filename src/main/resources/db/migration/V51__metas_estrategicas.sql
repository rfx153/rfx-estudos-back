CREATE TABLE metas_estrategicas (
    id BIGSERIAL PRIMARY KEY,
    usuario_fk BIGINT NOT NULL REFERENCES usuarios(id),
    categoria_fk BIGINT NOT NULL REFERENCES categorias(id),
    nome VARCHAR(180) NOT NULL CHECK (length(trim(nome)) > 0),
    descricao TEXT,
    periodicidade VARCHAR(12) NOT NULL CHECK (periodicidade IN ('MENSAL', 'TRIMESTRAL', 'SEMESTRAL', 'ANUAL')),
    periodo_referencia DATE NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'NAO_INICIADA'
        CHECK (status IN ('NAO_INICIADA', 'EM_ANDAMENTO', 'ALCANCADA', 'CANCELADA')),
    observacoes TEXT,
    CONSTRAINT ck_meta_estrategica_periodo CHECK (
        extract(day from periodo_referencia) = 1 AND (
            periodicidade = 'MENSAL'
            OR (periodicidade = 'TRIMESTRAL' AND extract(month from periodo_referencia) IN (1, 4, 7, 10))
            OR (periodicidade = 'SEMESTRAL' AND extract(month from periodo_referencia) IN (1, 7))
            OR (periodicidade = 'ANUAL' AND extract(month from periodo_referencia) = 1)
        )
    )
);
CREATE INDEX idx_metas_estrategicas_periodo
    ON metas_estrategicas (usuario_fk, periodicidade, periodo_referencia, categoria_fk);
