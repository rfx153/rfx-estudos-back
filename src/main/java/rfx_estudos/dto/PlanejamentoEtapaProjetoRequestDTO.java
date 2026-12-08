package rfx_estudos.dto;

import java.time.LocalDate;

public record PlanejamentoEtapaProjetoRequestDTO(
        String nome,
        String descricao,
        LocalDate dataFim,
        String status) {}
