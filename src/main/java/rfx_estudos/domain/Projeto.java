package rfx_estudos.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinTable;
import jakarta.persistence.ManyToMany;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "projetos")
public class Projeto extends EntidadeDoUsuario implements ComPrazo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 180)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String objetivo;

    @Column(name = "data_inicio")
    private LocalDate dataInicio;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Column(nullable = false, length = 30)
    private String status = "NAO_INICIADO";

    @Column(nullable = false, length = 20)
    private String prioridade = "MEDIA";

    @ManyToMany
    @JoinTable(name = "projeto_materias", joinColumns = @JoinColumn(name = "projeto_fk"),
            inverseJoinColumns = @JoinColumn(name = "materia_fk"))
    private Set<Materia> materias = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "projeto_materiais", joinColumns = @JoinColumn(name = "projeto_fk"),
            inverseJoinColumns = @JoinColumn(name = "material_fk"))
    private Set<Material> materiais = new HashSet<>();

    @ManyToMany
    @JoinTable(name = "projeto_planejamentos", joinColumns = @JoinColumn(name = "projeto_fk"),
            inverseJoinColumns = @JoinColumn(name = "planejamento_fk"))
    private Set<Planejamento> planejamentos = new HashSet<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em", nullable = false)
    private LocalDateTime atualizadoEm;

    @PrePersist void aoCriar() { criadoEm = LocalDateTime.now(); atualizadoEm = criadoEm; }
    @PreUpdate void aoAtualizar() { atualizadoEm = LocalDateTime.now(); }
    public void marcarAtualizado() { atualizadoEm = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getObjetivo() { return objetivo; }
    public void setObjetivo(String objetivo) { this.objetivo = objetivo; }
    public LocalDate getDataInicio() { return dataInicio; }
    public void setDataInicio(LocalDate dataInicio) { this.dataInicio = dataInicio; }
    public LocalDate getDataFim() { return dataDoPrazo(); }
    public void setDataFim(LocalDate dataFim) { atualizarDataDoPrazo(dataFim); }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getPrioridade() { return prioridade; }
    public void setPrioridade(String prioridade) { this.prioridade = prioridade; }
    public Set<Materia> getMaterias() { return materias; }
    public void setMaterias(Set<Materia> materias) { this.materias = materias; }
    public Set<Material> getMateriais() { return materiais; }
    public void setMateriais(Set<Material> materiais) { this.materiais = materiais; }
    public Set<Planejamento> getPlanejamentos() { return planejamentos; }
    public void setPlanejamentos(Set<Planejamento> planejamentos) { this.planejamentos = planejamentos; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
