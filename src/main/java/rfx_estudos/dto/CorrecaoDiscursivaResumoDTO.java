package rfx_estudos.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CorrecaoDiscursivaResumoDTO(
        Long id,
        Long questaoDiscursivaId,
        Long registroId,
        LocalDate dataRegistro,
        BigDecimal notaObtida,
        BigDecimal notaMaxima,
        String nomeCorretor,
        String feedback,
        Integer ordem) {}
