package rfx_estudos.domain;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.CascadeType;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "registros_discursivas")
public class RegistroDiscursiva extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @OneToOne(optional = false)
    @JoinColumn(name = "registro_fk", nullable = false, unique = true)
    private Registro registro;

    @ManyToOne
    @JoinColumn(name = "questao_discursiva_fk")
    private QuestaoDiscursiva questaoDiscursiva;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TipoDiscursiva tipo;

    @Column(nullable = false, length = 200)
    private String tema;

    @Column(name = "nota_obtida", precision = 7, scale = 2)
    private BigDecimal notaObtida;

    @Column(name = "nota_maxima", precision = 7, scale = 2)
    private BigDecimal notaMaxima;

    @Column(name = "feedback_correcao", columnDefinition = "TEXT")
    private String feedbackCorrecao;

    @OneToMany(mappedBy = "registroDiscursiva", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC, id ASC")
    private List<CorrecaoDiscursiva> correcoes = new ArrayList<>();

    public RegistroDiscursiva() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Registro getRegistro() { return registro; }
    public void setRegistro(Registro registro) { this.registro = registro; }

    public QuestaoDiscursiva getQuestaoDiscursiva() { return questaoDiscursiva; }
    public void setQuestaoDiscursiva(QuestaoDiscursiva questaoDiscursiva) {
        this.questaoDiscursiva = questaoDiscursiva;
    }

    public TipoDiscursiva getTipo() { return tipo; }
    public void setTipo(TipoDiscursiva tipo) { this.tipo = tipo; }

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public BigDecimal getNotaObtida() { return notaObtida; }
    public void setNotaObtida(BigDecimal notaObtida) { this.notaObtida = notaObtida; }

    public BigDecimal getNotaMaxima() { return notaMaxima; }
    public void setNotaMaxima(BigDecimal notaMaxima) { this.notaMaxima = notaMaxima; }

    public String getFeedbackCorrecao() { return feedbackCorrecao; }
    public void setFeedbackCorrecao(String feedbackCorrecao) {
        this.feedbackCorrecao = feedbackCorrecao;
    }

    public List<CorrecaoDiscursiva> getCorrecoes() { return correcoes; }
    public void setCorrecoes(List<CorrecaoDiscursiva> correcoes) {
        this.correcoes.clear();
        if (correcoes != null) {
            correcoes.forEach(this::adicionarCorrecao);
        }
    }

    public void adicionarCorrecao(CorrecaoDiscursiva correcao) {
        correcao.setRegistroDiscursiva(this);
        this.correcoes.add(correcao);
    }
}
