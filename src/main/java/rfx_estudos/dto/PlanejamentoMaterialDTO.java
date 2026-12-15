package rfx_estudos.dto;

import rfx_estudos.domain.Material;
import rfx_estudos.domain.PlanejamentoGrupoAssuntoItem;
import rfx_estudos.domain.PlanejamentoMaterialEstudo;
import rfx_estudos.domain.PlanejamentoMateria;
import rfx_estudos.domain.PlanejamentoMaterialModo;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.TipoRegistro;
import java.util.List;

public record PlanejamentoMaterialDTO(
        Long vinculoId,
        Material material,
        String nivel,
        Long planejamentoMateriaId,
        String materiaNome,
        Long itemId,
        Long assuntoId,
        String assuntoNome,
        TipoRegistro tipoRegistro,
        PlanejamentoMaterialModo modo,
        List<PlanejamentoMaterialEtapaDTO> etapas,
        boolean acompanhamentoPorEtapas) {

    public static PlanejamentoMaterialDTO from(PlanejamentoMaterialEstudo vinculo) {
        PlanejamentoGrupoAssuntoItem item = vinculo.getPlanejamentoGrupoAssuntoItem();
        PlanejamentoMateria materiaPlanejada = vinculo.getPlanejamentoMateria();
        boolean global = vinculo.getPlanejamento() != null;

        if (materiaPlanejada == null && item != null) {
            materiaPlanejada = item.getPlanejamentoGrupoAssunto().getPlanejamentoMateria();
        }

        return new PlanejamentoMaterialDTO(
                vinculo.getId(),
                vinculo.getMaterial(),
                global ? "PLANEJAMENTO" : item == null ? "MATERIA" : "ASSUNTO",
                materiaPlanejada == null ? null : materiaPlanejada.getId(),
                materiaPlanejada == null ? null : materiaPlanejada.getMateria().getNome(),
                item == null ? null : item.getId(),
                item == null ? null : item.getAssunto().getId(),
                item == null ? null : item.getAssunto().getNome(),
                vinculo.getTipoRegistro(),
                vinculo.getModo(),
                vinculo.getEtapas().stream().map(PlanejamentoMaterialEtapaDTO::from).toList(),
                acompanhamentoPorEtapas(vinculo));
    }

    private static boolean acompanhamentoPorEtapas(PlanejamentoMaterialEstudo vinculo) {
        PlanejamentoModoAcompanhamento modoPlanejamento = vinculo.getPlanejamento() != null
                ? vinculo.getPlanejamento().getModoAcompanhamento()
                : vinculo.getPlanejamentoMateria() != null
                    ? vinculo.getPlanejamentoMateria().getPlanejamento().getModoAcompanhamento()
                    : vinculo.getPlanejamentoGrupoAssuntoItem()
                        .getPlanejamentoGrupoAssunto()
                        .getPlanejamentoMateria()
                        .getPlanejamento()
                        .getModoAcompanhamento();
        return modoPlanejamento == PlanejamentoModoAcompanhamento.MATERIAIS
                || (modoPlanejamento == PlanejamentoModoAcompanhamento.HIBRIDO
                    && vinculo.getModo() == PlanejamentoMaterialModo.DIRECIONADO);
    }
}
