package rfx_estudos.dto;

public record PlanejamentoAssuntoOpcaoDTO(
        Long itemId,
        Long assuntoId,
        String assuntoNome,
        Long grupoId,
        String grupoNome) {}
