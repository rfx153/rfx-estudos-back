package rfx_estudos.dto;

import java.time.LocalDate;

public record ProjetoTarefaRequestDTO(
        String nome,
        String descricao,
        LocalDate dataFim,
        String status) {}
