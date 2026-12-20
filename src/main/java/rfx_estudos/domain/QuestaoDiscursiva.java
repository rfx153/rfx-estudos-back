package rfx_estudos.domain;

import java.math.BigDecimal;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "questoes_discursivas")
public class QuestaoDiscursiva extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "planejamento_materia_fk", nullable = false)
    private PlanejamentoMateria planejamentoMateria;

    @Column(nullable = false, length = 200)
    private String tema;

    @Column(columnDefinition = "TEXT")
    private String enunciado;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoDiscursiva tipo;

    @Column(name = "nota_maxima", precision = 7, scale = 2)
    private BigDecimal notaMaxima;

    private Integer ordem;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    @Column(nullable = false)
    private Boolean ativa = true;

    public QuestaoDiscursiva() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlanejamentoMateria getPlanejamentoMateria() { return planejamentoMateria; }
    public void setPlanejamentoMateria(PlanejamentoMateria planejamentoMateria) {
        this.planejamentoMateria = planejamentoMateria;
    }

    public Planejamento getPlanejamento() {
        return planejamentoMateria != null ? planejamentoMateria.getPlanejamento() : null;
    }

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }

    public TipoDiscursiva getTipo() { return tipo; }
    public void setTipo(TipoDiscursiva tipo) { this.tipo = tipo; }

    public BigDecimal getNotaMaxima() { return notaMaxima; }
    public void setNotaMaxima(BigDecimal notaMaxima) { this.notaMaxima = notaMaxima; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }

    public Boolean getAtiva() { return ativa; }
    public void setAtiva(Boolean ativa) { this.ativa = ativa; }
}
