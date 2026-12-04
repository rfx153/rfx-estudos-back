package rfx_estudos.domain;

import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "planejamento_materiais_estudo")
public class PlanejamentoMaterialEstudo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "material_fk", nullable = false)
    private Material material;

    @ManyToOne
    @JoinColumn(name = "planejamento_materia_fk")
    private PlanejamentoMateria planejamentoMateria;

    @ManyToOne
    @JoinColumn(name = "planejamento_grupo_assunto_item_fk")
    private PlanejamentoGrupoAssuntoItem planejamentoGrupoAssuntoItem;

    @Column(name = "data_vinculo", nullable = false, insertable = false, updatable = false)
    private LocalDateTime dataVinculo;

    public PlanejamentoMaterialEstudo() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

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

    public LocalDateTime getDataVinculo() { return dataVinculo; }
}
