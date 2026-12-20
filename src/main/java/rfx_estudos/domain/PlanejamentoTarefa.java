package rfx_estudos.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "planejamento_tarefas")
public class PlanejamentoTarefa extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "etapa_fk", nullable = false)
    private PlanejamentoEtapa etapa;
    @Column(nullable = false, length = 180) private String titulo;
    @Column(columnDefinition = "TEXT") private String descricao;
    @Column(nullable = false) private Integer ordem;
    @Column(name = "data_fim") private LocalDate dataFim;
    @Column(nullable = false) private Boolean concluida = false;
    @Column(name = "concluida_em") private LocalDateTime concluidaEm;
    @Column(name = "criado_em", nullable = false, updatable = false) private LocalDateTime criadoEm;
    @PrePersist void aoCriar() { criadoEm = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public PlanejamentoEtapa getEtapa() { return etapa; }
    public void setEtapa(PlanejamentoEtapa etapa) { this.etapa = etapa; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }
    public LocalDate getDataFim() { return dataFim; }
    public void setDataFim(LocalDate dataFim) { this.dataFim = dataFim; }
    public Boolean getConcluida() { return concluida; }
    public void setConcluida(Boolean concluida) { this.concluida = concluida; }
    public LocalDateTime getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(LocalDateTime concluidaEm) { this.concluidaEm = concluidaEm; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
