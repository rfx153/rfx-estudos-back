package rfx_estudos.dto;

import java.time.LocalDate;
import rfx_estudos.domain.PeriodicidadeMetaEstrategica;
import rfx_estudos.domain.StatusMetaEstrategica;

public record MetaEstrategicaDTO(Long id, String nome, String descricao, Long categoriaId,
        String categoriaNome, String categoriaCor, PeriodicidadeMetaEstrategica periodicidade,
        LocalDate periodoReferencia, StatusMetaEstrategica status, String observacoes) {}
