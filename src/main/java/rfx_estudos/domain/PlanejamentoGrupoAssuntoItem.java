package rfx_estudos.domain;

import java.time.LocalDate;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "planejamento_grupo_assunto_itens")
public class PlanejamentoGrupoAssuntoItem extends EntidadeDoUsuario implements ComPrazo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "planejamento_grupo_assunto_fk", nullable = false)
    private PlanejamentoGrupoAssunto planejamentoGrupoAssunto;

    @ManyToOne(optional = false)
    @JoinColumn(name = "assunto_fk", nullable = false)
    private Assunto assunto;

    @Column(nullable = false)
    private Short peso = 3;

    private Short dificuldade;

    private Integer ordem;

    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Column(columnDefinition = "TEXT")
    private String observacoes;

    public PlanejamentoGrupoAssuntoItem() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlanejamentoGrupoAssunto getPlanejamentoGrupoAssunto() {
        return planejamentoGrupoAssunto;
    }

    public void setPlanejamentoGrupoAssunto(
            PlanejamentoGrupoAssunto planejamentoGrupoAssunto) {
        this.planejamentoGrupoAssunto = planejamentoGrupoAssunto;
    }

    public Assunto getAssunto() { return assunto; }
    public void setAssunto(Assunto assunto) { this.assunto = assunto; }

    public Short getPeso() { return peso; }
    public void setPeso(Short peso) { this.peso = peso; }

    public Short getDificuldade() { return dificuldade; }
    public void setDificuldade(Short dificuldade) { this.dificuldade = dificuldade; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }

    public LocalDate getDataPrevista() { return dataDoPrazo(); }
    public void setDataPrevista(LocalDate dataPrevista) { atualizarDataDoPrazo(dataPrevista); }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
