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
import jakarta.persistence.UniqueConstraint;

@Entity
@Table(
        name = "metas_mensais",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_metas_mensais_categoria_mes",
                columnNames = {"categoria_fk", "mes_referencia"}))
public class MetaMensal extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(name = "mes_referencia", nullable = false)
    private LocalDate mesReferencia;

    @Column(name = "meta_minutos")
    private Integer metaMinutos;

    @Column(name = "meta_questoes")
    private Integer metaQuestoes;

    @Column(name = "meta_percentual_acertos")
    private Integer metaPercentualAcertos;

    public MetaMensal() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public LocalDate getMesReferencia() { return mesReferencia; }
    public void setMesReferencia(LocalDate mesReferencia) { this.mesReferencia = mesReferencia; }

    public Integer getMetaMinutos() { return metaMinutos; }
    public void setMetaMinutos(Integer metaMinutos) { this.metaMinutos = metaMinutos; }

    public Integer getMetaQuestoes() { return metaQuestoes; }
    public void setMetaQuestoes(Integer metaQuestoes) { this.metaQuestoes = metaQuestoes; }

    public Integer getMetaPercentualAcertos() { return metaPercentualAcertos; }
    public void setMetaPercentualAcertos(Integer metaPercentualAcertos) { this.metaPercentualAcertos = metaPercentualAcertos; }
}
