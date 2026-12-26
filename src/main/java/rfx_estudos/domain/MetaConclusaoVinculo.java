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
    ETAPA_MATERIAL_PLANEJAMENTO(PlanejamentoMaterialEtapa.class);

    private final Class<? extends EntidadeDoUsuario> entidade;

    MetaConclusaoVinculo(Class<? extends EntidadeDoUsuario> entidade) {
        this.entidade = entidade;
    }

    public Class<? extends EntidadeDoUsuario> getEntidade() { return entidade; }
}
