package rfx_estudos.domain;

import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.LocalTime;

import org.hibernate.annotations.NotFound;
import org.hibernate.annotations.NotFoundAction;

@Entity
@Table(name = "registros")
public class Registro extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    // Conexões com as tabelas de suporte
    @ManyToOne
    @JoinColumn(name = "materia_fk")
    private Materia materia;

    @ManyToOne
    @JoinColumn(name = "assunto_fk")
    private Assunto assunto;

    // Dados legados podem conter uma discursiva associada a outro tenant. O
    // filtro multiusuário deve ocultar essa associação, sem impedir a leitura
    // do registro e, por consequência, das listas de ciclos e projetos.
    @NotFound(action = NotFoundAction.IGNORE)
    @OneToOne(mappedBy = "registro", cascade = CascadeType.ALL, orphanRemoval = true)
    private RegistroDiscursiva discursiva;

    @ManyToOne
    @JoinColumn(name = "material_fk")
    private Material material;

    @ManyToOne
    @JoinColumn(name = "planejamento_fk")
    private Planejamento planejamento;

    @ManyToOne
    @JoinColumn(name = "projeto_fk")
    private Projeto projeto;

    @ManyToOne
    @JoinColumn(name = "projeto_etapa_fk")
    private ProjetoEtapa projetoEtapa;

    @ManyToOne
    @JoinColumn(name = "projeto_tarefa_fk")
    private ProjetoTarefa projetoTarefa;

    @ManyToOne
    @JoinColumn(name = "tipo_registro_fk")
    private TipoRegistro tipoRegistro;

    @Column(nullable = false)
    private Boolean concluido = false;

    @ManyToOne
    @JoinColumn(name = "planejamento_etapa_fk")
    private PlanejamentoItemEtapa planejamentoEtapa;

    @ManyToOne
    @JoinColumn(name = "planejamento_projeto_etapa_fk")
    private PlanejamentoEtapa planejamentoProjetoEtapa;

    @ManyToOne
    @JoinColumn(name = "planejamento_tarefa_fk")
    private PlanejamentoTarefa planejamentoTarefa;

    @ManyToOne
    @JoinColumn(name = "planejamento_materia_fk")
    private PlanejamentoMateria planejamentoMateria;

    @ManyToOne
    @JoinColumn(name = "planejamento_grupo_assunto_item_fk")
    private PlanejamentoGrupoAssuntoItem planejamentoGrupoAssuntoItem;

    @ManyToOne
    @JoinColumn(name = "planejamento_material_estudo_fk")
    private PlanejamentoMaterialEstudo planejamentoMaterialEstudo;

    @ManyToOne
    @JoinColumn(name = "planejamento_material_etapa_fk")
    private PlanejamentoMaterialEtapa planejamentoMaterialEtapa;

    @Column(name = "questoes_feitas")
    private Integer questoesFeitas = 0;

    @Column(name = "questoes_acertadas")
    private Integer questoesAcertadas = 0;

    // Campos de Controle da Sessão
    @Column(name = "data_estudo", nullable = false)
    private LocalDate dataEstudo = LocalDate.now();

    @Column(name = "horario_inicio")
    private LocalTime horarioInicio;

    @Column(name = "tempo_estudado", nullable = false)
    private LocalTime tempoEstudado;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    // Construtor Padrão
    public Registro() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Materia getMateria() { return materia; }
    public void setMateria(Materia materia) { this.materia = materia; }

    public Assunto getAssunto() { return assunto; }
    public void setAssunto(Assunto assunto) { this.assunto = assunto; }

    public RegistroDiscursiva getDiscursiva() { return discursiva; }
    public void setDiscursiva(RegistroDiscursiva discursiva) {
        this.discursiva = discursiva;
        if (discursiva != null) discursiva.setRegistro(this);
    }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

    public Planejamento getPlanejamento() { return planejamento; }
    public void setPlanejamento(Planejamento planejamento) { this.planejamento = planejamento; }

    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }

    public ProjetoEtapa getProjetoEtapa() { return projetoEtapa; }
    public void setProjetoEtapa(ProjetoEtapa projetoEtapa) { this.projetoEtapa = projetoEtapa; }

    public ProjetoTarefa getProjetoTarefa() { return projetoTarefa; }
    public void setProjetoTarefa(ProjetoTarefa projetoTarefa) { this.projetoTarefa = projetoTarefa; }

    public TipoRegistro getTipoRegistro() { return tipoRegistro; }
    public void setTipoRegistro(TipoRegistro tipoRegistro) { this.tipoRegistro = tipoRegistro; }

    public Boolean getConcluido() { return concluido; }
    public void setConcluido(Boolean concluido) { this.concluido = concluido; }

    public PlanejamentoItemEtapa getPlanejamentoEtapa() { return planejamentoEtapa; }
    public void setPlanejamentoEtapa(PlanejamentoItemEtapa planejamentoEtapa) {
        this.planejamentoEtapa = planejamentoEtapa;
    }

    public PlanejamentoEtapa getPlanejamentoProjetoEtapa() { return planejamentoProjetoEtapa; }
    public void setPlanejamentoProjetoEtapa(PlanejamentoEtapa planejamentoProjetoEtapa) {
        this.planejamentoProjetoEtapa = planejamentoProjetoEtapa;
    }

    public PlanejamentoTarefa getPlanejamentoTarefa() { return planejamentoTarefa; }
    public void setPlanejamentoTarefa(PlanejamentoTarefa planejamentoTarefa) {
        this.planejamentoTarefa = planejamentoTarefa;
    }

    public PlanejamentoMateria getPlanejamentoMateria() { return planejamentoMateria; }
    public void setPlanejamentoMateria(PlanejamentoMateria planejamentoMateria) {
        this.planejamentoMateria = planejamentoMateria;
    }

    public PlanejamentoGrupoAssuntoItem getPlanejamentoGrupoAssuntoItem() {
        return planejamentoGrupoAssuntoItem;
    }
    public void setPlanejamentoGrupoAssuntoItem(
            PlanejamentoGrupoAssuntoItem planejamentoGrupoAssuntoItem) {
        this.planejamentoGrupoAssuntoItem = planejamentoGrupoAssuntoItem;
    }

    public PlanejamentoMaterialEstudo getPlanejamentoMaterialEstudo() {
        return planejamentoMaterialEstudo;
    }
    public void setPlanejamentoMaterialEstudo(
            PlanejamentoMaterialEstudo planejamentoMaterialEstudo) {
        this.planejamentoMaterialEstudo = planejamentoMaterialEstudo;
    }

    public PlanejamentoMaterialEtapa getPlanejamentoMaterialEtapa() {
        return planejamentoMaterialEtapa;
    }
    public void setPlanejamentoMaterialEtapa(
            PlanejamentoMaterialEtapa planejamentoMaterialEtapa) {
        this.planejamentoMaterialEtapa = planejamentoMaterialEtapa;
    }

    public Integer getQuestoesFeitas() { return questoesFeitas; }
    public void setQuestoesFeitas(Integer questoesFeitas) { this.questoesFeitas = questoesFeitas; }

    public Integer getQuestoesAcertadas() { return questoesAcertadas; }
    public void setQuestoesAcertadas(Integer questoesAcertadas) { this.questoesAcertadas = questoesAcertadas; }

    public LocalDate getDataEstudo() { return dataEstudo; }
    public void setDataEstudo(LocalDate dataEstudo) { this.dataEstudo = dataEstudo; }

    public LocalTime getHorarioInicio() { return horarioInicio; }
    public void setHorarioInicio(LocalTime horarioInicio) { this.horarioInicio = horarioInicio; }

    public LocalTime getTempoEstudado() { return tempoEstudado; }
    public void setTempoEstudado(LocalTime tempoEstudado) { this.tempoEstudado = tempoEstudado; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
