package rfx_estudos.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.CascadeType;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Table;

@Entity
@Table(name = "planejamento_materiais_estudo")
public class PlanejamentoMaterialEstudo extends EntidadeDoUsuario implements ComPrazo {
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "material_fk", nullable = false)
    private Material material;

    @ManyToOne
    @JoinColumn(name = "planejamento_fk")
    private Planejamento planejamento;

    @ManyToOne
    @JoinColumn(name = "planejamento_materia_fk")
    private PlanejamentoMateria planejamentoMateria;

    @ManyToOne
    @JoinColumn(name = "planejamento_grupo_assunto_item_fk")
    private PlanejamentoGrupoAssuntoItem planejamentoGrupoAssuntoItem;

    @ManyToOne
    @JoinColumn(name = "tipo_registro_fk")
    private TipoRegistro tipoRegistro;

    @Column(name = "data_vinculo", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dataVinculo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PlanejamentoMaterialModo modo = PlanejamentoMaterialModo.APOIO;

    @OneToMany(mappedBy = "planejamentoMaterialEstudo", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("ordem ASC, id ASC")
    private List<PlanejamentoMaterialEtapa> etapas = new ArrayList<>();

    public PlanejamentoMaterialEstudo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

    public Planejamento getPlanejamento() { return planejamento; }
    public void setPlanejamento(Planejamento planejamento) { this.planejamento = planejamento; }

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

    public TipoRegistro getTipoRegistro() { return tipoRegistro; }
    public void setTipoRegistro(TipoRegistro tipoRegistro) { this.tipoRegistro = tipoRegistro; }

    public LocalDateTime getDataVinculo() { return dataVinculo; }

    public PlanejamentoMaterialModo getModo() { return modo; }
    public void setModo(PlanejamentoMaterialModo modo) { this.modo = modo; }

    public List<PlanejamentoMaterialEtapa> getEtapas() { return etapas; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
