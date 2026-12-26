package rfx_estudos.dto;

import java.time.LocalDate;
import java.util.List;

public record MetaConclusaoPrazoDTO(
        String chave, String origem, Long categoriaId, String categoriaNome,
        LocalDate dataPrevista, boolean concluidoNaOrigem,
        MetaConclusaoDestinoDTO item, List<MetaConclusaoDTO> metas) {
}
