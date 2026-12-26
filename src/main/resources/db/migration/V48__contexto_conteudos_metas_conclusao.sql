ALTER TABLE metas_conclusao
    ADD COLUMN planejamento_materia_fk BIGINT REFERENCES planejamento_materias(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_assunto_fk BIGINT REFERENCES planejamento_grupo_assunto_itens(id) ON DELETE SET NULL,
    ADD COLUMN material_item_fk BIGINT REFERENCES material_itens(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_material_fk BIGINT REFERENCES planejamento_materiais_estudo(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_material_etapa_fk BIGINT REFERENCES planejamento_material_etapas(id) ON DELETE SET NULL;

ALTER TABLE metas_conclusao DROP CONSTRAINT ck_meta_conclusao_vinculo;
ALTER TABLE metas_conclusao ADD CONSTRAINT ck_meta_conclusao_vinculo CHECK (
    num_nonnulls(
        planejamento_fk, materia_fk, assunto_fk, material_fk, projeto_fk, projeto_etapa_fk,
        planejamento_materia_fk, planejamento_assunto_fk, material_item_fk,
        planejamento_material_fk, planejamento_material_etapa_fk
    ) <= 1
);
