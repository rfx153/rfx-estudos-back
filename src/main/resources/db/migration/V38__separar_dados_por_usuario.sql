DO $$
DECLARE
    quantidade_usuarios bigint;
    primeiro_usuario_id bigint;
    tabela text;
    tabelas text[] := ARRAY[
        'assuntos',
        'categorias',
        'ciclo_itens',
        'ciclos',
        'correcoes_discursivas',
        'materiais',
        'materias',
        'metas_diarias',
        'metas_materias',
        'metas_mensais',
        'metas_semanais',
        'planejamento_etapas',
        'planejamento_grupo_assunto_itens',
        'planejamento_grupos_assuntos',
        'planejamento_grupos_materias',
        'planejamento_item_etapas',
        'planejamento_materiais_estudo',
        'planejamento_material_etapas',
        'planejamento_materias',
        'planejamento_tarefas',
        'planejamentos',
        'projeto_etapa_historico',
        'projeto_etapas',
        'projeto_horas',
        'projeto_links',
        'projeto_observacoes',
        'projeto_tarefas',
        'projetos',
        'questoes_discursivas',
        'registros',
        'registros_discursivas',
        'tarefas_diarias'
    ];
BEGIN
    SELECT COUNT(*), MIN(id)
      INTO quantidade_usuarios, primeiro_usuario_id
      FROM public.usuarios;

    IF quantidade_usuarios <> 1 THEN
        RAISE EXCEPTION
            'A separacao dos dados exige exatamente um usuario existente; encontrados: %',
            quantidade_usuarios;
    END IF;

    FOREACH tabela IN ARRAY tabelas LOOP
        EXECUTE format(
            'ALTER TABLE public.%I ADD COLUMN usuario_fk bigint',
            tabela);
        EXECUTE format(
            'UPDATE public.%I SET usuario_fk = $1',
            tabela)
            USING primeiro_usuario_id;
        EXECUTE format(
            'ALTER TABLE public.%I ALTER COLUMN usuario_fk SET NOT NULL',
            tabela);
        EXECUTE format(
            'ALTER TABLE public.%I ADD CONSTRAINT %I FOREIGN KEY (usuario_fk) REFERENCES public.usuarios(id)',
            tabela,
            'fk_' || tabela || '_usuario');
        EXECUTE format(
            'CREATE INDEX %I ON public.%I (usuario_fk)',
            'idx_' || tabela || '_usuario',
            tabela);
    END LOOP;
END
$$;

ALTER TABLE public.categorias
    DROP CONSTRAINT categorias_nome_key;

CREATE UNIQUE INDEX uk_categorias_usuario_nome
    ON public.categorias (usuario_fk, lower(nome));
