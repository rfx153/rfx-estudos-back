package rfx_estudos.dto;

import java.time.LocalDate;

import rfx_estudos.domain.MaterialItem;
import rfx_estudos.domain.MaterialItemTipo;
import rfx_estudos.domain.PlanejamentoMaterialEtapa;

public record PlanejamentoMaterialEtapaDTO(
        Long id,
        Long materialItemId,
        Long itemPaiId,
        MaterialItemTipo tipo,
        String nome,
        Integer ordem,
        Boolean concluida,
        LocalDate dataConclusao) {

    public static PlanejamentoMaterialEtapaDTO from(PlanejamentoMaterialEtapa etapa) {
        MaterialItem item = etapa.getMaterialItem();
        return new PlanejamentoMaterialEtapaDTO(
                etapa.getId(),
                item == null ? null : item.getId(),
                item == null || item.getItemPai() == null ? null : item.getItemPai().getId(),
                item == null ? null : item.getTipo(),
                etapa.getNome(),
                etapa.getOrdem(),
                etapa.getConcluida(),
                etapa.getDataConclusao());
    }
}
