package rfx_estudos.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "assuntos")
public class Assunto extends EntidadeDoUsuario implements ComPrazo {
    @jakarta.persistence.ManyToOne(fetch = jakarta.persistence.FetchType.LAZY, cascade = {jakarta.persistence.CascadeType.PERSIST, jakarta.persistence.CascadeType.MERGE})
    @jakarta.persistence.JoinColumn(name = "prazo_fk")
    private Prazo prazo;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(nullable = false)
    private Boolean ativo = true;

    @ManyToOne
    @JoinColumn(name = "materia_fk", nullable = false) // Mapeia a FK do banco
    private Materia materia;

    // Construtor Padrão
    public Assunto() {}

    // Getters e Setters
    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public Materia getMateria() { return materia; }
    public void setMateria(Materia materia) { this.materia = materia; }
    @com.fasterxml.jackson.annotation.JsonIgnore
    public Prazo getPrazo() { return prazo; }
    public void setPrazo(Prazo prazo) { this.prazo = prazo; }
}
