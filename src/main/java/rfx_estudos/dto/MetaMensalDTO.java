package rfx_estudos.dto;

import java.time.LocalDate;

public class MetaMensalDTO {

    private Long categoriaId;
    private LocalDate mesReferencia;
    private Integer metaMinutos;
    private Integer metaQuestoes;
    private Integer metaPercentualAcertos;

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public LocalDate getMesReferencia() { return mesReferencia; }
    public void setMesReferencia(LocalDate mesReferencia) { this.mesReferencia = mesReferencia; }

    public Integer getMetaMinutos() { return metaMinutos; }
    public void setMetaMinutos(Integer metaMinutos) { this.metaMinutos = metaMinutos; }

    public Integer getMetaQuestoes() { return metaQuestoes; }
    public void setMetaQuestoes(Integer metaQuestoes) { this.metaQuestoes = metaQuestoes; }

    public Integer getMetaPercentualAcertos() { return metaPercentualAcertos; }
    public void setMetaPercentualAcertos(Integer metaPercentualAcertos) { this.metaPercentualAcertos = metaPercentualAcertos; }
}
