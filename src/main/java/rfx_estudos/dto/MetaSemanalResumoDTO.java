package rfx_estudos.dto;

import java.time.LocalDate;

public record MetaSemanalResumoDTO(
        Long id,
        Long categoriaId,
        String categoriaNome,
        LocalDate inicioSemana,
        Integer metaMinutos,
        Long tempoRealizadoMinutos) {}
