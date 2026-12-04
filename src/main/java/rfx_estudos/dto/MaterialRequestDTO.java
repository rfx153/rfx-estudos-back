package rfx_estudos.dto;

public class MaterialRequestDTO {

    private Long tipoMaterialId;
    private String nome;
    private String link;
    private String descricao;

    public MaterialRequestDTO() {}

    public Long getTipoMaterialId() { return tipoMaterialId; }
    public void setTipoMaterialId(Long tipoMaterialId) { this.tipoMaterialId = tipoMaterialId; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getLink() { return link; }
    public void setLink(String link) { this.link = link; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
}
