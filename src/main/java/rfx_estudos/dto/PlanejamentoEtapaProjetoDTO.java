package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import rfx_estudos.domain.PlanejamentoTarefa;

public record PlanejamentoEtapaProjetoDTO(
        Long id,
        String nome,
        String descricao,
        Integer ordem,
        LocalDate dataFim,
        String status,
        LocalDateTime criadoEm,
        List<PlanejamentoTarefa> tarefas) {}
