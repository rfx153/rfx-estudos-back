package rfx_estudos.dto;

public record PlanejamentoMaterialEtapaRequestDTO(
        String nome,
        Integer ordem,
        Boolean concluida) {}
