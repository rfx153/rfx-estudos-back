package rfx_estudos.domain;

import java.time.LocalDate;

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
@Table(name = "planejamento_material_etapas")
public class PlanejamentoMaterialEtapa extends EntidadeDoUsuario implements ComPrazo {
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(optional = false)
    @JoinColumn(name = "planejamento_material_estudo_fk", nullable = false)
    private PlanejamentoMaterialEstudo planejamentoMaterialEstudo;

    @ManyToOne(optional = false)
    @JoinColumn(name = "material_item_fk", nullable = false)
    private MaterialItem materialItem;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false)
    private Integer ordem;

    @Column(nullable = false)
    private Boolean concluida = false;

    @Column(name = "data_conclusao")
    private LocalDate dataConclusao;

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public PlanejamentoMaterialEstudo getPlanejamentoMaterialEstudo() {
        return planejamentoMaterialEstudo;
    }
    public void setPlanejamentoMaterialEstudo(
            PlanejamentoMaterialEstudo planejamentoMaterialEstudo) {
        this.planejamentoMaterialEstudo = planejamentoMaterialEstudo;
    }

    public MaterialItem getMaterialItem() { return materialItem; }
    public void setMaterialItem(MaterialItem materialItem) { this.materialItem = materialItem; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }

    public Boolean getConcluida() { return concluida; }
    public void setConcluida(Boolean concluida) { this.concluida = concluida; }

    public LocalDate getDataConclusao() { return dataConclusao; }
    public void setDataConclusao(LocalDate dataConclusao) { this.dataConclusao = dataConclusao; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
