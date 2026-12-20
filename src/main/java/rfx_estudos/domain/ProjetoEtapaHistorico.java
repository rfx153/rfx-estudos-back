package rfx_estudos.domain;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity
@Table(name = "projeto_etapa_historico")
public class ProjetoEtapaHistorico extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "projeto_fk", nullable = false) private Projeto projeto;
    @JsonIgnore @ManyToOne @JoinColumn(name = "etapa_fk") private ProjetoEtapa etapa;
    @Column(name = "etapa_nome", nullable = false, length = 180) private String etapaNome;
    @Column(name = "concluida_em", nullable = false, updatable = false) private LocalDateTime concluidaEm;
    @PrePersist void aoCriar() { if (concluidaEm == null) concluidaEm = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public ProjetoEtapa getEtapa() { return etapa; }
    public void setEtapa(ProjetoEtapa etapa) { this.etapa = etapa; }
    public String getEtapaNome() { return etapaNome; }
    public void setEtapaNome(String etapaNome) { this.etapaNome = etapaNome; }
    public LocalDateTime getConcluidaEm() { return concluidaEm; }
}
