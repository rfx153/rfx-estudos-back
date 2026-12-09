package rfx_estudos.dto;

public class MaterialVinculoRequestDTO {

    private Long materialId;
    private Long tipoRegistroId;

    public MaterialVinculoRequestDTO() {}

    public Long getMaterialId() { return materialId; }
    public void setMaterialId(Long materialId) { this.materialId = materialId; }

    public Long getTipoRegistroId() { return tipoRegistroId; }
    public void setTipoRegistroId(Long tipoRegistroId) { this.tipoRegistroId = tipoRegistroId; }
}
