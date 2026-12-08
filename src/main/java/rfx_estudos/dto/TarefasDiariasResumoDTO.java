package rfx_estudos.dto;

import java.time.LocalDate;
import java.util.List;

public record TarefasDiariasResumoDTO(
        LocalDate data,
        long total,
        long concluidas,
        long pendentes,
        List<TarefaDiariaDTO> tarefas) {}
