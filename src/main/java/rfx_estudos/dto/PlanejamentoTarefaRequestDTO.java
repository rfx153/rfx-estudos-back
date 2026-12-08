package rfx_estudos.dto;

import java.time.LocalDate;

public record PlanejamentoTarefaRequestDTO(
        String titulo,
        String descricao,
        LocalDate dataFim,
        Boolean concluida) {}
