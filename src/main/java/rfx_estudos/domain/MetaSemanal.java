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
        name = "metas_semanais",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_metas_semanais_categoria_inicio",
                columnNames = {"categoria_fk", "inicio_semana"}))
public class MetaSemanal extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(name = "inicio_semana", nullable = false)
    private LocalDate inicioSemana;

    @Column(name = "meta_minutos")
    private Integer metaMinutos;

    @Column(name = "meta_questoes")
    private Integer metaQuestoes;

    @Column(name = "meta_percentual_acertos")
    private Integer metaPercentualAcertos;

    public MetaSemanal() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public LocalDate getInicioSemana() { return inicioSemana; }
    public void setInicioSemana(LocalDate inicioSemana) { this.inicioSemana = inicioSemana; }

    public Integer getMetaMinutos() { return metaMinutos; }
    public void setMetaMinutos(Integer metaMinutos) { this.metaMinutos = metaMinutos; }

    public Integer getMetaQuestoes() { return metaQuestoes; }
    public void setMetaQuestoes(Integer metaQuestoes) { this.metaQuestoes = metaQuestoes; }

    public Integer getMetaPercentualAcertos() { return metaPercentualAcertos; }
    public void setMetaPercentualAcertos(Integer metaPercentualAcertos) { this.metaPercentualAcertos = metaPercentualAcertos; }
}
