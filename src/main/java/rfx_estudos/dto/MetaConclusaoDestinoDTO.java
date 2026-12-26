package rfx_estudos.dto;

import rfx_estudos.domain.MetaConclusaoVinculo;

public record MetaConclusaoDestinoDTO(
        MetaConclusaoVinculo tipoVinculo, Long id, String nome, String rotulo,
        MetaConclusaoVinculo contextoTipo, Long contextoId, String contextoNome) {
}
