package rfx_estudos.dto;

import rfx_estudos.domain.MaterialItemTipo;

public record MaterialItemRequestDTO(
        Long itemPaiId,
        MaterialItemTipo tipo,
        String nome,
        Integer ordem,
        String descricao,
        String link,
        Integer duracaoMinutos) {}
