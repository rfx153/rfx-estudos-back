package rfx_estudos.dto;

import java.time.LocalDate;
import rfx_estudos.domain.MetaConclusaoVinculo;

public record MetaConclusaoRequestDTO(
        String nome, Long categoriaId, String descricao,
        LocalDate dataInicio, LocalDate dataLimite,
        MetaConclusaoVinculo tipoVinculo, Long vinculoId) {
}
