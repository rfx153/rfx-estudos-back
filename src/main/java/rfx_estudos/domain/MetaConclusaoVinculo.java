package rfx_estudos.domain;

public enum MetaConclusaoVinculo {
    SEM_VINCULO(null),
    PLANEJAMENTO(Planejamento.class),
    MATERIA(Materia.class),
    ASSUNTO(Assunto.class),
    MATERIAL(Material.class),
    PROJETO(Projeto.class),
    ETAPA_PROJETO(ProjetoEtapa.class),
    MATERIA_PLANEJAMENTO(PlanejamentoMateria.class),
    ASSUNTO_PLANEJAMENTO(PlanejamentoGrupoAssuntoItem.class),
    ITEM_MATERIAL(MaterialItem.class),
    MATERIAL_PLANEJAMENTO(PlanejamentoMaterialEstudo.class),
    ETAPA_MATERIAL_PLANEJAMENTO(PlanejamentoMaterialEtapa.class),
    BLOCO_ASSUNTOS_PLANEJAMENTO(PlanejamentoGrupoAssunto.class),
    ETAPA_ASSUNTO_PLANEJAMENTO(PlanejamentoItemEtapa.class),
    ETAPA_PLANEJAMENTO(PlanejamentoEtapa.class),
    TAREFA_PLANEJAMENTO(PlanejamentoTarefa.class),
    TAREFA_PROJETO(ProjetoTarefa.class);

    private final Class<? extends EntidadeDoUsuario> entidade;

    MetaConclusaoVinculo(Class<? extends EntidadeDoUsuario> entidade) {
        this.entidade = entidade;
    }

    public Class<? extends EntidadeDoUsuario> getEntidade() { return entidade; }
}
