package rfx_estudos.dto;

import java.math.BigDecimal;

import rfx_estudos.domain.TipoDiscursiva;

public class QuestaoDiscursivaRequestDTO {

    private String tema;
    private String enunciado;
    private TipoDiscursiva tipo;
    private Long planejamentoMateriaId;
    private BigDecimal notaMaxima;
    private Integer ordem;
    private String observacoes;

    public QuestaoDiscursivaRequestDTO() {}

    public String getTema() { return tema; }
    public void setTema(String tema) { this.tema = tema; }

    public String getEnunciado() { return enunciado; }
    public void setEnunciado(String enunciado) { this.enunciado = enunciado; }

    public TipoDiscursiva getTipo() { return tipo; }
    public void setTipo(TipoDiscursiva tipo) { this.tipo = tipo; }

    public Long getPlanejamentoMateriaId() { return planejamentoMateriaId; }
    public void setPlanejamentoMateriaId(Long planejamentoMateriaId) {
        this.planejamentoMateriaId = planejamentoMateriaId;
    }

    public BigDecimal getNotaMaxima() { return notaMaxima; }
    public void setNotaMaxima(BigDecimal notaMaxima) { this.notaMaxima = notaMaxima; }

    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }

    public String getObservacoes() { return observacoes; }
    public void setObservacoes(String observacoes) { this.observacoes = observacoes; }
}
