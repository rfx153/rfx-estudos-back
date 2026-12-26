package rfx_estudos.domain;

import java.time.LocalDate;
import org.hibernate.annotations.DynamicUpdate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "metas_conclusao")
@DynamicUpdate
public class MetaConclusao extends EntidadeDoUsuario implements ComPrazo {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 180)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_inicio", nullable = false)
    private LocalDate dataInicio;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Column(nullable = false)
    private boolean concluida;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_fk")
    private Planejamento planejamento;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "materia_fk")
    private Materia materia;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assunto_fk")
    private Assunto assunto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_fk")
    private Material material;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_fk")
    private Projeto projeto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_etapa_fk")
    private ProjetoEtapa projetoEtapa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_materia_fk")
    private PlanejamentoMateria planejamentoMateria;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_assunto_fk")
    private PlanejamentoGrupoAssuntoItem planejamentoAssunto;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "material_item_fk")
    private MaterialItem materialItem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_material_fk")
    private PlanejamentoMaterialEstudo planejamentoMaterial;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_material_etapa_fk")
    private PlanejamentoMaterialEtapa planejamentoMaterialEtapa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_bloco_assuntos_fk")
    private PlanejamentoGrupoAssunto planejamentoBlocoAssuntos;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_assunto_etapa_fk")
    private PlanejamentoItemEtapa planejamentoAssuntoEtapa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_etapa_fk")
    private PlanejamentoEtapa planejamentoEtapa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "planejamento_tarefa_fk")
    private PlanejamentoTarefa planejamentoTarefa;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "projeto_tarefa_fk")
    private ProjetoTarefa projetoTarefa;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataLimite() { return dataDoPrazo(); }
    public void setDataLimite(LocalDate dataLimite) { atualizarDataDoPrazo(dataLimite); }
    public boolean isConcluida() { return concluida; }
    public void setConcluida(boolean concluida) { this.concluida = concluida; }
    public Planejamento getPlanejamento() { return planejamento; }
    public void setPlanejamento(Planejamento planejamento) { this.planejamento = planejamento; }
    public Materia getMateria() { return materia; }
    public void setMateria(Materia materia) { this.materia = materia; }
    public Assunto getAssunto() { return assunto; }
    public void setAssunto(Assunto assunto) { this.assunto = assunto; }
    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public ProjetoEtapa getProjetoEtapa() { return projetoEtapa; }
    public void setProjetoEtapa(ProjetoEtapa projetoEtapa) { this.projetoEtapa = projetoEtapa; }
    public PlanejamentoMateria getPlanejamentoMateria() { return planejamentoMateria; }
    public void setPlanejamentoMateria(PlanejamentoMateria valor) { this.planejamentoMateria = valor; }
    public PlanejamentoGrupoAssuntoItem getPlanejamentoAssunto() { return planejamentoAssunto; }
    public void setPlanejamentoAssunto(PlanejamentoGrupoAssuntoItem valor) { this.planejamentoAssunto = valor; }
    public MaterialItem getMaterialItem() { return materialItem; }
    public void setMaterialItem(MaterialItem valor) { this.materialItem = valor; }
    public PlanejamentoMaterialEstudo getPlanejamentoMaterial() { return planejamentoMaterial; }
    public void setPlanejamentoMaterial(PlanejamentoMaterialEstudo valor) { this.planejamentoMaterial = valor; }
    public PlanejamentoMaterialEtapa getPlanejamentoMaterialEtapa() { return planejamentoMaterialEtapa; }
    public void setPlanejamentoMaterialEtapa(PlanejamentoMaterialEtapa valor) { this.planejamentoMaterialEtapa = valor; }
    public PlanejamentoGrupoAssunto getPlanejamentoBlocoAssuntos() { return planejamentoBlocoAssuntos; }
    public void setPlanejamentoBlocoAssuntos(PlanejamentoGrupoAssunto valor) { this.planejamentoBlocoAssuntos = valor; }
    public PlanejamentoItemEtapa getPlanejamentoAssuntoEtapa() { return planejamentoAssuntoEtapa; }
    public void setPlanejamentoAssuntoEtapa(PlanejamentoItemEtapa valor) { this.planejamentoAssuntoEtapa = valor; }
    public PlanejamentoEtapa getPlanejamentoEtapa() { return planejamentoEtapa; }
    public void setPlanejamentoEtapa(PlanejamentoEtapa valor) { this.planejamentoEtapa = valor; }
    public PlanejamentoTarefa getPlanejamentoTarefa() { return planejamentoTarefa; }
    public void setPlanejamentoTarefa(PlanejamentoTarefa valor) { this.planejamentoTarefa = valor; }
    public ProjetoTarefa getProjetoTarefa() { return projetoTarefa; }
    public void setProjetoTarefa(ProjetoTarefa valor) { this.projetoTarefa = valor; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
