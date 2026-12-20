package rfx_estudos.domain;

import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

@Entity @Table(name = "projeto_links")
public class ProjetoLink extends EntidadeDoUsuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY) private Long id;
    @JsonIgnore @ManyToOne(optional = false) @JoinColumn(name = "projeto_fk", nullable = false) private Projeto projeto;
    @Column(nullable = false, length = 180) private String titulo;
    @Column(nullable = false, columnDefinition = "TEXT") private String url;
    @Column(name = "criado_em", nullable = false, updatable = false) private LocalDateTime criadoEm;
    @PrePersist void aoCriar() { criadoEm = LocalDateTime.now(); }
    public Long getId() { return id; }
    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }
    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
