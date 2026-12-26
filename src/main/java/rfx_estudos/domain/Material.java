package rfx_estudos.domain;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "materiais")
public class Material extends EntidadeDoUsuario implements ComPrazo {
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "tipo_material_fk")
    private TipoMaterial tipoMaterial;

    @Column(nullable = false, length = 255)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String link;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "data_cadastro", nullable = false, updatable = false)
    private LocalDateTime dataCadastro;

    @JsonIgnore
    @OneToMany(mappedBy = "material")
    @OrderBy("ordem ASC, id ASC")
    private List<MaterialItem> itens = new ArrayList<>();

    public Material() {}

    @PrePersist
    private void preencherDataCadastro() {
        if (dataCadastro == null) dataCadastro = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public TipoMaterial getTipoMaterial() { return tipoMaterial; }
    public void setTipoMaterial(TipoMaterial tipoMaterial) { this.tipoMaterial = tipoMaterial; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public LocalDateTime getDataCadastro() { return dataCadastro; }

    public List<MaterialItem> getItens() { return itens; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
