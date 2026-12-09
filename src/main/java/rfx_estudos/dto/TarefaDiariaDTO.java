package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalTime;
import rfx_estudos.domain.TarefaDiariaTipo;

public record TarefaDiariaDTO(
        Long id,
        LocalDate data,
        LocalTime horarioPrevisto,
        Boolean concluida,
        TarefaDiariaTipo tipo,
        Long entidadeId,
        String nome,
        String contexto,
        TarefaDiariaCategoriaDTO categoria) {}
