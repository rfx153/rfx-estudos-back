package rfx_estudos.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import rfx_estudos.domain.TarefaDiariaTipo;

public class TarefaDiariaRequestDTO {
    private Long categoriaId;
    private LocalDate data;
    private LocalTime horarioPrevisto;
    private TarefaDiariaTipo tipo;
    private Long entidadeId;
    private String titulo;

    public TarefaDiariaRequestDTO() {}

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHorarioPrevisto() { return horarioPrevisto; }
    public void setHorarioPrevisto(LocalTime horarioPrevisto) {
        this.horarioPrevisto = horarioPrevisto;
    }

    public TarefaDiariaTipo getTipo() { return tipo; }
    public void setTipo(TarefaDiariaTipo tipo) { this.tipo = tipo; }

    public Long getEntidadeId() { return entidadeId; }
    public void setEntidadeId(Long entidadeId) { this.entidadeId = entidadeId; }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
}
