package rfx_estudos.domain;

import java.time.LocalDate;
import java.time.LocalDateTime;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "projeto_tarefas")
public class ProjetoTarefa extends EntidadeDoUsuario implements ComPrazo {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "etapa_fk", nullable = false)
    private ProjetoEtapa etapa;
    @Column(nullable = false, length = 180) private String nome;
    @Column(columnDefinition = "TEXT") private String descricao;
    @Column(nullable = false) private Integer ordem;
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;
    @Column(nullable = false, length = 30) private String status = "NAO_INICIADA";
    @Column(name = "concluida_em") private LocalDateTime concluidaEm;
    @Column(name = "criado_em", nullable = false, updatable = false) private LocalDateTime criadoEm;

    @PrePersist void aoCriar() { criadoEm = LocalDateTime.now(); }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public ProjetoEtapa getEtapa() { return etapa; }
    public void setEtapa(ProjetoEtapa etapa) { this.etapa = etapa; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public Integer getOrdem() { return ordem; }
    public void setOrdem(Integer ordem) { this.ordem = ordem; }
    public LocalDate getDataFim() { return dataDoPrazo(); }
    public void setDataFim(LocalDate dataFim) { atualizarDataDoPrazo(dataFim); }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public LocalDateTime getConcluidaEm() { return concluidaEm; }
    public void setConcluidaEm(LocalDateTime concluidaEm) { this.concluidaEm = concluidaEm; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
