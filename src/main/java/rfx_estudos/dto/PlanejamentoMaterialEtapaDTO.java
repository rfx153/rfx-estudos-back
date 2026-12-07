package rfx_estudos.dto;

import java.time.LocalDate;

import rfx_estudos.domain.PlanejamentoMaterialEtapa;

public record PlanejamentoMaterialEtapaDTO(
        Long id,
        String nome,
        Integer ordem,
        Boolean concluida,
        LocalDate dataConclusao) {

    public static PlanejamentoMaterialEtapaDTO from(PlanejamentoMaterialEtapa etapa) {
        return new PlanejamentoMaterialEtapaDTO(
                etapa.getId(),
                etapa.getNome(),
                etapa.getOrdem(),
                etapa.getConcluida(),
                etapa.getDataConclusao());
    }
}
