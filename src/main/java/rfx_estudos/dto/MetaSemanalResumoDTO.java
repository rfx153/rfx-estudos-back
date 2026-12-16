package rfx_estudos.dto;

import java.time.LocalDate;

public record MetaSemanalResumoDTO(
        Long id,
        Long categoriaId,
        String categoriaNome,
        String categoriaCor,
        LocalDate inicioSemana,
        Integer metaMinutos,
        Integer metaQuestoes,
        Integer metaPercentualAcertos,
        Long tempoRealizadoMinutos,
        Long questoesRealizadas,
        Long questoesAcertadas,
        Integer percentualAcertosRealizado) {}
