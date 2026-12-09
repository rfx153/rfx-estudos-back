package rfx_estudos.dto;

public record MetaMateriaResumoDTO(
        Long id,
        Long categoriaId,
        String categoriaNome,
        String categoriaCor,
        Long materiaId,
        String materiaNome,
        Integer metaSemanalMinutos,
        Long metaPeriodoMinutos,
        Long tempoRealizadoMinutos) {}
