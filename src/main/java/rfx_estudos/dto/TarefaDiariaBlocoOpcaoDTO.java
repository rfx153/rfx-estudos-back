package rfx_estudos.dto;

public record TarefaDiariaBlocoOpcaoDTO(
        Long id,
        String nome,
        Long planejamentoId,
        String planejamentoNome,
        Long categoriaId) {}
