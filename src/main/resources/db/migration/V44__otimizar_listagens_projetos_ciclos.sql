-- As consultas da aplicação sempre incluem usuario_fk por causa do isolamento
-- multi-tenant. Índices compostos evitam varrer dados de outros usuários antes
-- de ordenar ou localizar os agregados de projetos e ciclos.
CREATE INDEX idx_projetos_usuario_data_fim_nome
    ON public.projetos (usuario_fk, data_fim, nome);

CREATE INDEX idx_ciclos_usuario_nome
    ON public.ciclos (usuario_fk, nome);

CREATE INDEX idx_projeto_etapas_usuario_projeto_ordem
    ON public.projeto_etapas (usuario_fk, projeto_fk, ordem);

CREATE INDEX idx_projeto_tarefas_usuario_etapa_ordem
    ON public.projeto_tarefas (usuario_fk, etapa_fk, ordem);

CREATE INDEX idx_projeto_horas_usuario_projeto_data
    ON public.projeto_horas (usuario_fk, projeto_fk, data DESC, criado_em DESC);

CREATE INDEX idx_projeto_links_usuario_projeto_titulo
    ON public.projeto_links (usuario_fk, projeto_fk, titulo);

CREATE INDEX idx_projeto_observacoes_usuario_projeto_criado
    ON public.projeto_observacoes (usuario_fk, projeto_fk, criado_em DESC);

CREATE INDEX idx_projeto_historico_usuario_projeto_concluida
    ON public.projeto_etapa_historico (usuario_fk, projeto_fk, concluida_em DESC);

CREATE INDEX idx_registros_usuario_projeto_data
    ON public.registros (usuario_fk, projeto_fk, data_estudo DESC, id DESC)
    WHERE projeto_fk IS NOT NULL;
