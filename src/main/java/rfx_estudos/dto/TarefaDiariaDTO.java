package rfx_estudos.dto;

import java.time.LocalDate;
import rfx_estudos.domain.TarefaDiariaTipo;

public record TarefaDiariaDTO(
        Long id,
        LocalDate data,
        Boolean concluida,
        TarefaDiariaTipo tipo,
        Long entidadeId,
        String nome,
        String contexto,
        TarefaDiariaCategoriaDTO categoria) {}
