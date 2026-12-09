package rfx_estudos.repository;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.time.LocalDate;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityManager;
import rfx_estudos.app.AppApplication;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.TarefaDiaria;

@SpringBootTest(classes = AppApplication.class)
@Transactional
class TarefaDiariaRepositoryIntegrationTest {

    @Autowired private TarefaDiariaRepository tarefaRepository;
    @Autowired private MateriaRepository materiaRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private EntityManager entityManager;

    @Test
    void deveConcluirTarefaDaMesmaMateriaEDataDoRegistro() {
        Categoria categoria = criarCategoria("CATEGORIA TESTE CONCLUSAO");
        Materia materia = new Materia();
        materia.setNome("Matéria temporária do teste de tarefas");
        materia.setAtivo(true);
        materia = materiaRepository.saveAndFlush(materia);

        TarefaDiaria tarefa = new TarefaDiaria();
        tarefa.setCategoria(categoria);
        tarefa.setMateria(materia);
        tarefa.setData(LocalDate.of(2026, 12, 8));
        tarefa.setConcluida(false);
        tarefa = tarefaRepository.saveAndFlush(tarefa);

        int atualizadas = tarefaRepository.concluirCorrespondentes(
                tarefa.getData(), categoria.getId(), materia.getId(), null, null, null);
        entityManager.clear();

        assertThat(atualizadas).isEqualTo(1);
        assertThat(tarefaRepository.findById(tarefa.getId()).orElseThrow().getConcluida()).isTrue();
        assertThat(tarefaRepository.listarPorData(tarefa.getData(), categoria.getId()))
                .extracting(TarefaDiaria::getId)
                .contains(tarefa.getId());
    }

    @Test
    void naoDeveAceitarTarefaSemEntidadeRelacionada() {
        TarefaDiaria tarefa = novaTarefa();
        tarefa.setCategoria(criarCategoria("CATEGORIA TESTE SEM DESTINO"));

        assertThatThrownBy(() -> tarefaRepository.saveAndFlush(tarefa))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @Test
    void deveAceitarTarefaAvulsaComTitulo() {
        TarefaDiaria tarefa = novaTarefa();
        tarefa.setTitulo("Academia");

        TarefaDiaria salva = tarefaRepository.saveAndFlush(tarefa);
        Categoria filtro = criarCategoria("CATEGORIA TESTE FILTRO TAREFA AVULSA");

        assertThat(salva.getId()).isNotNull();
        assertThat(salva.getTitulo()).isEqualTo("Academia");
        assertThat(salva.getCategoria()).isNull();
        assertThat(tarefaRepository.listarPorData(tarefa.getData(), filtro.getId()))
                .extracting(TarefaDiaria::getId)
                .contains(salva.getId());
    }

    @Test
    void naoDeveAceitarTarefaComMaisDeUmaEntidadeRelacionada() {
        Categoria categoria = criarCategoria("CATEGORIA TESTE DOIS DESTINOS");
        Materia materia = new Materia();
        materia.setNome("Matéria temporária da restrição");
        materia.setAtivo(true);
        materia = materiaRepository.saveAndFlush(materia);
        Material material = new Material();
        material.setNome("Material temporário da restrição");
        material.setAtivo(true);
        entityManager.persist(material);
        entityManager.flush();
        TarefaDiaria tarefa = novaTarefa();
        tarefa.setCategoria(categoria);
        tarefa.setMateria(materia);
        tarefa.setMaterial(material);

        assertThatThrownBy(() -> tarefaRepository.saveAndFlush(tarefa))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    private TarefaDiaria novaTarefa() {
        TarefaDiaria tarefa = new TarefaDiaria();
        tarefa.setData(LocalDate.of(2026, 12, 8));
        tarefa.setConcluida(false);
        return tarefa;
    }

    private Categoria criarCategoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setAtivo(true);
        categoria.setCor("#2563EB");
        return categoriaRepository.saveAndFlush(categoria);
    }
}
