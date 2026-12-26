package rfx_estudos.dto;

import rfx_estudos.domain.MetaConclusaoVinculo;
import java.util.List;

public record MetaConclusaoDestinoDTO(
        MetaConclusaoVinculo tipoVinculo, Long id, String nome, String rotulo,
        MetaConclusaoVinculo contextoTipo, Long contextoId, String contextoNome,
        List<MetaConclusaoCaminhoDTO> caminho) {
}
