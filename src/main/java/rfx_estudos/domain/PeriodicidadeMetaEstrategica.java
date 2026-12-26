package rfx_estudos.domain;

import java.time.LocalDate;

public enum PeriodicidadeMetaEstrategica {
    MENSAL(1), TRIMESTRAL(3), SEMESTRAL(6), ANUAL(12);
    private final int meses;
    PeriodicidadeMetaEstrategica(int meses) { this.meses = meses; }
    public boolean referenciaValida(LocalDate data) {
        return data != null && data.getDayOfMonth() == 1 && (data.getMonthValue() - 1) % meses == 0;
    }
}
