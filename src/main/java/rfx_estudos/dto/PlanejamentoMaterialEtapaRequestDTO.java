package rfx_estudos.dto;

public record PlanejamentoMaterialEtapaRequestDTO(
        Long materialItemId,
        String nome,
        Integer ordem,
        Boolean concluida) {

    public PlanejamentoMaterialEtapaRequestDTO(
            String nome,
            Integer ordem,
            Boolean concluida) {
        this(null, nome, ordem, concluida);
    }
}
