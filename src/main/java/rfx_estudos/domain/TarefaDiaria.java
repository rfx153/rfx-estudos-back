package rfx_estudos.domain;

import java.time.LocalDate;
import java.time.LocalTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "tarefas_diarias")
public class TarefaDiaria extends EntidadeDoUsuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "categoria_fk")
    private Categoria categoria;

    @ManyToOne
    @JoinColumn(name = "materia_fk")
    private Materia materia;

    @ManyToOne
    @JoinColumn(name = "projeto_fk")
    private Projeto projeto;

    @ManyToOne
    @JoinColumn(name = "material_fk")
    private Material material;

    @ManyToOne
    @JoinColumn(name = "planejamento_grupo_materia_fk")
    private PlanejamentoGrupoMateria planejamentoGrupoMateria;

    @Column(length = 180)
    private String titulo;

    @Column(nullable = false)
    private LocalDate data;

    @Column(name = "horario_previsto")
    private LocalTime horarioPrevisto;

    @Column(nullable = false)
    private Boolean concluida = false;

    public TarefaDiaria() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }

    public Categoria getCategoria() { return categoria; }
    public void setCategoria(Categoria categoria) { this.categoria = categoria; }

    public Materia getMateria() { return materia; }
    public void setMateria(Materia materia) { this.materia = materia; }

    public Projeto getProjeto() { return projeto; }
    public void setProjeto(Projeto projeto) { this.projeto = projeto; }

    public Material getMaterial() { return material; }
    public void setMaterial(Material material) { this.material = material; }

    public PlanejamentoGrupoMateria getPlanejamentoGrupoMateria() {
        return planejamentoGrupoMateria;
    }
    public void setPlanejamentoGrupoMateria(PlanejamentoGrupoMateria planejamentoGrupoMateria) {
        this.planejamentoGrupoMateria = planejamentoGrupoMateria;
    }

    public String getTitulo() { return titulo; }
    public void setTitulo(String titulo) { this.titulo = titulo; }

    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }

    public LocalTime getHorarioPrevisto() { return horarioPrevisto; }
    public void setHorarioPrevisto(LocalTime horarioPrevisto) {
        this.horarioPrevisto = horarioPrevisto;
    }

    public Boolean getConcluida() { return concluida; }
    public void setConcluida(Boolean concluida) { this.concluida = concluida; }
}
