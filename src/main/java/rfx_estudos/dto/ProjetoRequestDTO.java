package rfx_estudos.dto;

import java.time.LocalDate;
import java.util.List;

public record ProjetoRequestDTO(
        Long categoriaId,
        String nome,
        String objetivo,
        LocalDate dataInicio,
        LocalDate dataFim,
        String status,
        String prioridade,
        List<Long> materiaIds,
        List<Long> materialIds,
        List<Long> planejamentoIds) {}
