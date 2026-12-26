package rfx_estudos.domain;

import java.time.LocalDate;

public interface ComPrazo {
    Prazo getPrazo();
    void setPrazo(Prazo prazo);
    default LocalDate dataDoPrazo() { return getPrazo() == null ? null : getPrazo().getDataPrevista(); }
    default void atualizarDataDoPrazo(LocalDate data) {
        if (getPrazo() == null && data != null) setPrazo(new Prazo());
        if (getPrazo() != null) getPrazo().setDataPrevista(data);
    }
}
