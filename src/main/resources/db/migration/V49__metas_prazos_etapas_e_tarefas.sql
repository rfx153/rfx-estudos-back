ALTER TABLE metas_conclusao
    ADD COLUMN planejamento_bloco_assuntos_fk BIGINT REFERENCES planejamento_grupos_assuntos(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_assunto_etapa_fk BIGINT REFERENCES planejamento_item_etapas(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_etapa_fk BIGINT REFERENCES planejamento_etapas(id) ON DELETE SET NULL,
    ADD COLUMN planejamento_tarefa_fk BIGINT REFERENCES planejamento_tarefas(id) ON DELETE SET NULL,
    ADD COLUMN projeto_tarefa_fk BIGINT REFERENCES projeto_tarefas(id) ON DELETE SET NULL;

ALTER TABLE metas_conclusao DROP CONSTRAINT ck_meta_conclusao_vinculo;
ALTER TABLE metas_conclusao ADD CONSTRAINT ck_meta_conclusao_vinculo CHECK (
    num_nonnulls(
        planejamento_fk, materia_fk, assunto_fk, material_fk, projeto_fk, projeto_etapa_fk,
        planejamento_materia_fk, planejamento_assunto_fk, material_item_fk,
        planejamento_material_fk, planejamento_material_etapa_fk,
        planejamento_bloco_assuntos_fk, planejamento_assunto_etapa_fk,
        planejamento_etapa_fk, planejamento_tarefa_fk, projeto_tarefa_fk
    ) <= 1
);
