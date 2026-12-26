package rfx_estudos.dto;

import rfx_estudos.domain.MetaConclusaoVinculo;

public record MetaConclusaoCaminhoDTO(
        String chave, String nome, String rotulo, MetaConclusaoVinculo tipoVinculo, Long id) {
}
