package rfx_estudos.domain;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "projeto_observacoes")
public class ProjetoObservacao extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "projeto_fk", nullable = false) private Projeto projeto;
    @Column(nullable = false, columnDefinition = "TEXT") private String texto;
    @Column(name = "criado_em", nullable = false, updatable = false) private LocalDateTime criadoEm;
    @PrePersist void aoCriar() { criadoEm = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public String getTexto() { return texto; }
    public void setTexto(String texto) { this.texto = texto; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
