CREATE TABLE metas_conclusao (
    id BIGSERIAL PRIMARY KEY,
    usuario_fk BIGINT NOT NULL REFERENCES usuarios(id),
    categoria_fk BIGINT NOT NULL REFERENCES categorias(id),
    nome VARCHAR(180) NOT NULL CHECK (length(trim(nome)) > 0),
    descricao TEXT,
    data_inicio DATE NOT NULL,
    data_limite DATE,
    concluida BOOLEAN NOT NULL DEFAULT FALSE,
    planejamento_fk BIGINT REFERENCES planejamentos(id) ON DELETE SET NULL,
    materia_fk BIGINT REFERENCES materias(id) ON DELETE SET NULL,
    assunto_fk BIGINT REFERENCES assuntos(id) ON DELETE SET NULL,
    material_fk BIGINT REFERENCES materiais(id) ON DELETE SET NULL,
    projeto_fk BIGINT REFERENCES projetos(id) ON DELETE SET NULL,
    projeto_etapa_fk BIGINT REFERENCES projeto_etapas(id) ON DELETE SET NULL,
    CONSTRAINT ck_meta_conclusao_datas CHECK (data_limite IS NULL OR data_limite >= data_inicio),
    CONSTRAINT ck_meta_conclusao_vinculo CHECK (
        num_nonnulls(planejamento_fk, materia_fk, assunto_fk, material_fk, projeto_fk, projeto_etapa_fk) <= 1
    )
);

CREATE INDEX idx_metas_conclusao_usuario_categoria_prazo
    ON metas_conclusao (usuario_fk, categoria_fk, concluida, data_limite);
