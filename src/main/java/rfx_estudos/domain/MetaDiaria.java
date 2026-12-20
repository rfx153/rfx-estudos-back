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
        name = "metas_diarias",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_metas_diarias_categoria_data",
                columnNames = {"categoria_fk", "data"}))
public class MetaDiaria extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "meta_minutos")
    private Integer metaMinutos;

    @Column(name = "meta_questoes")
    private Integer metaQuestoes;

    @Column(name = "meta_percentual_acertos")
    private Integer metaPercentualAcertos;

    public MetaDiaria() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public Integer getMetaMinutos() { return metaMinutos; }
    public void setMetaMinutos(Integer metaMinutos) { this.metaMinutos = metaMinutos; }

    public Integer getMetaQuestoes() { return metaQuestoes; }
    public void setMetaQuestoes(Integer metaQuestoes) { this.metaQuestoes = metaQuestoes; }

    public Integer getMetaPercentualAcertos() { return metaPercentualAcertos; }
    public void setMetaPercentualAcertos(Integer metaPercentualAcertos) { this.metaPercentualAcertos = metaPercentualAcertos; }
}
