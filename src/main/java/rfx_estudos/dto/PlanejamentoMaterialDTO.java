package rfx_estudos.dto;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoMateria;

public record PlanejamentoMaterialDTO(
        Long vinculoId,
        Material material,
        String nivel,
        Long planejamentoMateriaId,
        String materiaNome,
        Long itemId,
        Long assuntoId,
        String assuntoNome) {

    public static PlanejamentoMaterialDTO from(PlanejamentoMaterialEstudo vinculo) {
        PlanejamentoGrupoAssuntoItem item = vinculo.getPlanejamentoGrupoAssuntoItem();
        PlanejamentoMateria materiaPlanejada = vinculo.getPlanejamentoMateria();

        if (materiaPlanejada == null && item != null) {
            materiaPlanejada = item.getPlanejamentoGrupoAssunto().getPlanejamentoMateria();
        }

        return new PlanejamentoMaterialDTO(
                vinculo.getId(),
                vinculo.getMaterial(),
                item == null ? "MATERIA" : "ASSUNTO",
                materiaPlanejada == null ? null : materiaPlanejada.getId(),
                materiaPlanejada == null ? null : materiaPlanejada.getMateria().getNome(),
                item == null ? null : item.getId(),
                item == null ? null : item.getAssunto().getId(),
                item == null ? null : item.getAssunto().getNome());
    }
}
