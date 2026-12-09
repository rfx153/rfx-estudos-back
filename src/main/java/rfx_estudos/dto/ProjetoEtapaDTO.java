package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import rfx_estudos.domain.ProjetoTarefa;

public record ProjetoEtapaDTO(
        Long id,
        String nome,
        String descricao,
        Integer ordem,
        LocalDate dataFim,
        String status,
        Integer estimativaMinutos,
        LocalDateTime concluidaEm,
        LocalDateTime criadoEm,
        List<ProjetoTarefa> tarefas) {}
