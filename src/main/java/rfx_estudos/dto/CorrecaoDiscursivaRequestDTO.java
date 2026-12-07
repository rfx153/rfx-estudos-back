package rfx_estudos.dto;

import java.math.BigDecimal;

public record CorrecaoDiscursivaRequestDTO(
        BigDecimal notaObtida,
        BigDecimal notaMaxima,
        String nomeCorretor,
        String feedback) {}
