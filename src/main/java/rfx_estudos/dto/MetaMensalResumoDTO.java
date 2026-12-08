package rfx_estudos.dto;

import java.time.LocalDate;

public record MetaMensalResumoDTO(
        Long id,
        Long categoriaId,
        String categoriaNome,
        LocalDate mesReferencia,
        Integer metaMinutos,
        Long tempoRealizadoMinutos) {}
