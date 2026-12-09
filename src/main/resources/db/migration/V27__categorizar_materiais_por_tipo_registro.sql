ALTER TABLE planejamento_materiais_estudo
    ADD COLUMN tipo_registro_fk BIGINT;

ALTER TABLE planejamento_materiais_estudo
    ADD CONSTRAINT fk_planejamento_material_tipo_registro
    FOREIGN KEY (tipo_registro_fk) REFERENCES tipos_registro(id);

CREATE INDEX idx_planejamento_material_tipo_registro
    ON planejamento_materiais_estudo(tipo_registro_fk);
