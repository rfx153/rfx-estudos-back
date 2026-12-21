-- Índices derivados das consultas reais dos repositórios. A V38 adicionou
-- índices isolados em usuario_fk; estes compostos permitem filtrar o tenant e
-- já entregar os dados na ordem utilizada pela aplicação.

-- Cadastros e biblioteca.
CREATE INDEX idx_categorias_usuario_ativo_nome
    ON public.categorias (usuario_fk, ativo, nome);

CREATE INDEX idx_materias_usuario_ativo_nome
    ON public.materias (usuario_fk, ativo, nome);

CREATE INDEX idx_materias_usuario_nome_normalizado
    ON public.materias (usuario_fk, lower(btrim(nome)));

CREATE INDEX idx_assuntos_usuario_materia_ativo_nome
    ON public.assuntos (usuario_fk, materia_fk, ativo, nome);

CREATE INDEX idx_assuntos_usuario_materia_nome_normalizado
    ON public.assuntos (usuario_fk, materia_fk, lower(btrim(nome)));

CREATE INDEX idx_materiais_usuario_ativo_nome
    ON public.materiais (usuario_fk, ativo, nome);

CREATE INDEX idx_materiais_usuario_tipo_ativo_nome
    ON public.materiais (usuario_fk, tipo_material_fk, ativo, nome);

CREATE INDEX idx_material_itens_usuario_material_ativo_ordem
    ON public.material_itens (usuario_fk, material_fk, ativo, ordem, id);

-- Planejamentos e ciclos.
CREATE INDEX idx_planejamentos_usuario_nome
    ON public.planejamentos (usuario_fk, nome);

CREATE INDEX idx_planejamentos_usuario_categoria_nome
    ON public.planejamentos (usuario_fk, categoria_fk, nome);

CREATE INDEX idx_planejamentos_usuario_categoria_ativo_nome
    ON public.planejamentos (usuario_fk, categoria_fk, ativo, nome);

CREATE INDEX idx_ciclos_usuario_categoria_nome
    ON public.ciclos (usuario_fk, categoria_fk, nome);

CREATE INDEX idx_ciclo_itens_usuario_ciclo_conclusao
    ON public.ciclo_itens (usuario_fk, ciclo_fk, concluido_em DESC, id DESC)
    WHERE concluido_em IS NOT NULL;

CREATE INDEX idx_ciclo_itens_usuario_materia_pendente
    ON public.ciclo_itens (usuario_fk, materia_fk, ciclo_fk)
    WHERE ativo = TRUE AND concluido_em IS NULL AND materia_fk IS NOT NULL;

CREATE INDEX idx_ciclo_itens_usuario_bloco_pendente
    ON public.ciclo_itens (usuario_fk, planejamento_grupo_materia_fk, ciclo_fk)
    WHERE ativo = TRUE
      AND concluido_em IS NULL
      AND planejamento_grupo_materia_fk IS NOT NULL;

-- Histórico de estudo: é a maior tabela e participa das listagens, filtros e
-- consolidações de metas. O id completa a ordenação estável da paginação.
CREATE INDEX idx_registros_usuario_data
    ON public.registros (usuario_fk, data_estudo DESC, id DESC);

CREATE INDEX idx_registros_usuario_categoria_data
    ON public.registros (usuario_fk, categoria_fk, data_estudo DESC, id DESC);

CREATE INDEX idx_registros_usuario_materia_data
    ON public.registros (usuario_fk, materia_fk, data_estudo DESC, id DESC);

CREATE INDEX idx_registros_usuario_planejamento_data
    ON public.registros (usuario_fk, planejamento_fk, data_estudo DESC, id DESC)
    WHERE planejamento_fk IS NOT NULL;

CREATE INDEX idx_registros_usuario_assunto_data
    ON public.registros (usuario_fk, assunto_fk, data_estudo DESC, id DESC)
    WHERE assunto_fk IS NOT NULL;

CREATE INDEX idx_registros_usuario_material_data
    ON public.registros (usuario_fk, material_fk, data_estudo DESC, id DESC)
    WHERE material_fk IS NOT NULL;

CREATE INDEX idx_registros_usuario_tipo_data
    ON public.registros (usuario_fk, tipo_registro_fk, data_estudo DESC, id DESC)
    WHERE tipo_registro_fk IS NOT NULL;

-- Tarefas e discursivas.
CREATE INDEX idx_tarefas_diarias_usuario_data_ordem
    ON public.tarefas_diarias
       (usuario_fk, data, concluida, horario_previsto NULLS LAST, id);

CREATE INDEX idx_tarefas_diarias_usuario_categoria_data
    ON public.tarefas_diarias
       (usuario_fk, categoria_fk, data, concluida, horario_previsto NULLS LAST, id);

CREATE INDEX idx_questoes_usuario_materia_ativa_ordem
    ON public.questoes_discursivas
       (usuario_fk, planejamento_materia_fk, ativa, ordem, id);

CREATE INDEX idx_registros_discursivas_usuario_questao
    ON public.registros_discursivas (usuario_fk, questao_discursiva_fk, registro_fk);

-- Atualiza estatísticas depois da criação para o planejador considerar os
-- índices imediatamente após o deploy.
ANALYZE public.categorias;
ANALYZE public.materias;
ANALYZE public.assuntos;
ANALYZE public.materiais;
ANALYZE public.material_itens;
ANALYZE public.planejamentos;
ANALYZE public.ciclos;
ANALYZE public.ciclo_itens;
ANALYZE public.registros;
ANALYZE public.tarefas_diarias;
ANALYZE public.questoes_discursivas;
ANALYZE public.registros_discursivas;
