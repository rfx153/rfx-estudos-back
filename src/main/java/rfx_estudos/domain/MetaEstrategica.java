package rfx_estudos.domain;

import java.time.LocalDate;
import jakarta.persistence.*;

@Entity
@Table(name = "metas_estrategicas")
public class MetaEstrategica extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @ManyToOne(optional = false, fetch = FetchType.LAZY)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;
    @Column(nullable = false, length = 180)
    private String nome;
    @Column(columnDefinition = "TEXT")
    private String descricao;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 12)
    private PeriodicidadeMetaEstrategica periodicidade;
    @Column(name = "periodo_referencia", nullable = false)
    private LocalDate periodoReferencia;
    @Enumerated(EnumType.STRING) @Column(nullable = false, length = 20)
    private StatusMetaEstrategica status = StatusMetaEstrategica.NAO_INICIADA;
    @Column(columnDefinition = "TEXT")
    private String observacoes;
    public Long getId() { return id; }
    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public PeriodicidadeMetaEstrategica getPeriodicidade() { return periodicidade; }
    public void setPeriodicidade(PeriodicidadeMetaEstrategica periodicidade) { this.periodicidade = periodicidade; }
    public LocalDate getPeriodoReferencia() { return periodoReferencia; }
    public void setPeriodoReferencia(LocalDate periodoReferencia) { this.periodoReferencia = periodoReferencia; }
    public StatusMetaEstrategica getStatus() { return status; }
    public void setStatus(StatusMetaEstrategica status) { this.status = status; }
    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
