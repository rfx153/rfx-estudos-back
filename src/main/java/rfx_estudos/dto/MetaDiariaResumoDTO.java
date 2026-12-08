package rfx_estudos.dto;

import java.time.LocalDate;

public record MetaDiariaResumoDTO(
        Long id,
        Long categoriaId,
        String categoriaNome,
        LocalDate data,
        Integer metaMinutos,
        Long tempoRealizadoMinutos) {}
