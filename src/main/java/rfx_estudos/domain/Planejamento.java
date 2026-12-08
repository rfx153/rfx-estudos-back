package rfx_estudos.domain;

import java.time.LocalDate;

import jakarta.persistence.*;

@Entity
@Table(name = "planejamentos")
public class Planejamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "categoria_fk", nullable = false)
    private Categoria categoria;

    @Column(nullable = false, length = 150)
    private String nome;

    @Column(columnDefinition = "TEXT")
    private String descricao;

    @Column(name = "data_fim_prevista")
    private LocalDate dataFimPrevista;

    @Column(nullable = false)
    private Boolean ativo = true;

    @Enumerated(EnumType.STRING)
    @Column(name = "modo_acompanhamento", nullable = false, length = 20)
    private PlanejamentoModoAcompanhamento modoAcompanhamento;

    public Planejamento() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }

    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }

    public LocalDate getDataFimPrevista() { return dataFimPrevista; }
    public void setDataFimPrevista(LocalDate dataFimPrevista) { this.dataFimPrevista = dataFimPrevista; }

    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }

    public PlanejamentoModoAcompanhamento getModoAcompanhamento() {
        return modoAcompanhamento;
    }
    public void setModoAcompanhamento(
            PlanejamentoModoAcompanhamento modoAcompanhamento) {
        this.modoAcompanhamento = modoAcompanhamento;
    }
}
