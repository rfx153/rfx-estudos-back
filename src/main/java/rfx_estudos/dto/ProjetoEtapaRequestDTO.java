package rfx_estudos.dto;

import java.time.LocalDate;

public record ProjetoEtapaRequestDTO(
        String nome,
        String descricao,
        Integer ordem,
        LocalDate dataFim,
        String status,
        Integer estimativaMinutos) {}
