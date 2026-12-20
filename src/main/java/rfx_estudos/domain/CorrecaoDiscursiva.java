package rfx_estudos.domain;

import java.math.BigDecimal;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "correcoes_discursivas")
public class CorrecaoDiscursiva extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "registro_discursiva_fk", nullable = false)
    private RegistroDiscursiva registroDiscursiva;

    @Column(name = "nota_obtida", nullable = false, precision = 7, scale = 2)
    private BigDecimal notaObtida;

    @Column(name = "nota_maxima", nullable = false, precision = 7, scale = 2)
    private BigDecimal notaMaxima;

    @Column(name = "nome_corretor", nullable = false, length = 150)
    private String nomeCorretor;

    @Column(name = "feedback", columnDefinition = "TEXT")
    private String feedback;

    @Column(nullable = false)
    private Integer ordem;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public RegistroDiscursiva getRegistroDiscursiva() { return registroDiscursiva; }
    public void setRegistroDiscursiva(RegistroDiscursiva registroDiscursiva) {
        this.registroDiscursiva = registroDiscursiva;
    }

    public BigDecimal getNotaObtida() { return notaObtida; }
    public void setNotaObtida(BigDecimal notaObtida) { this.notaObtida = notaObtida; }

    public BigDecimal getNotaMaxima() { return notaMaxima; }
    public void setNotaMaxima(BigDecimal notaMaxima) { this.notaMaxima = notaMaxima; }

    public String getNomeCorretor() { return nomeCorretor; }
    public void setNomeCorretor(String nomeCorretor) { this.nomeCorretor = nomeCorretor; }

    public String getFeedback() { return feedback; }
    public void setFeedback(String feedback) { this.feedback = feedback; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }
}
