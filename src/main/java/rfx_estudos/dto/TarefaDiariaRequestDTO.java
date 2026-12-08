package rfx_estudos.dto;

import java.time.LocalDate;

import rfx_estudos.domain.TarefaDiariaTipo;

public class TarefaDiariaRequestDTO {
    private Long categoriaId;
    private LocalDate data;
    private TarefaDiariaTipo tipo;
    private Long entidadeId;

    public TarefaDiariaRequestDTO() {}

    public Long getCategoriaId() { return categoriaId; }
    public void setCategoriaId(Long categoriaId) { this.categoriaId = categoriaId; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public TarefaDiariaTipo getTipo() { return tipo; }
    public void setTipo(TarefaDiariaTipo tipo) { this.tipo = tipo; }

    public Long getEntidadeId() { return entidadeId; }
    public void setEntidadeId(Long entidadeId) { this.entidadeId = entidadeId; }
}
