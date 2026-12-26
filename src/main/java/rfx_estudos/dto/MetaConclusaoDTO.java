package rfx_estudos.dto;

import java.time.LocalDate;
import rfx_estudos.domain.MetaConclusaoVinculo;

public record MetaConclusaoDTO(
        Long id, String nome, Long categoriaId, String categoriaNome, String categoriaCor,
        String descricao, LocalDate dataInicio, LocalDate dataLimite, boolean concluida,
        MetaConclusaoVinculo tipoVinculo, Long vinculoId, String vinculoNome,
        String vinculoRotulo, MetaConclusaoVinculo contextoTipo, Long contextoId, String contextoNome) {
}
