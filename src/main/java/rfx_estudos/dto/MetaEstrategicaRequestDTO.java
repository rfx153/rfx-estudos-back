package rfx_estudos.dto;

import java.time.LocalDate;
import rfx_estudos.domain.PeriodicidadeMetaEstrategica;
import rfx_estudos.domain.StatusMetaEstrategica;

public record MetaEstrategicaRequestDTO(String nome, String descricao, Long categoriaId,
        PeriodicidadeMetaEstrategica periodicidade, LocalDate periodoReferencia,
        StatusMetaEstrategica status, String observacoes) {}
