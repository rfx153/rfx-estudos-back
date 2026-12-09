package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Material;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.PlanejamentoGrupoMateria;
import rfx_estudos.domain.Projeto;
import rfx_estudos.domain.Registro;
import rfx_estudos.domain.TarefaDiaria;
import rfx_estudos.domain.TarefaDiariaTipo;
import rfx_estudos.dto.TarefaDiariaConclusaoDTO;
import rfx_estudos.dto.TarefaDiariaRequestDTO;
import rfx_estudos.repository.CategoriaRepository;
import rfx_estudos.repository.MaterialRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoMateriaRepository;
import rfx_estudos.repository.ProjetoRepository;
import rfx_estudos.repository.TarefaDiariaRepository;

@ExtendWith(MockitoExtension.class)
class TarefaDiariaServiceTest {

    @Mock private TarefaDiariaRepository tarefaRepository;
    @Mock private MateriaRepository materiaRepository;
    @Mock private ProjetoRepository projetoRepository;
    @Mock private MaterialRepository materialRepository;
    @Mock private CategoriaRepository categoriaRepository;
    @Mock private PlanejamentoGrupoMateriaRepository grupoMateriaRepository;

    @InjectMocks private TarefaDiariaService service;

    @Test
    void deveCriarTarefaDeMateriaNaCategoriaInformada() {
        Categoria concurso = categoria(1L, "CONCURSO");
        Materia materia = new Materia();
        materia.setId(10L);
        materia.setNome("Banco de Dados");
        materia.getCategorias().add(concurso);
        TarefaDiariaRequestDTO dados = dados(TarefaDiariaTipo.MATERIA, 10L);
        when(categoriaRepository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(concurso));
        when(materiaRepository.findByIdAndAtivoTrue(10L)).thenReturn(Optional.of(materia));
        when(tarefaRepository.save(any(TarefaDiaria.class))).thenAnswer(invocacao -> {
            TarefaDiaria tarefa = invocacao.getArgument(0);
            tarefa.setId(1L);
            return tarefa;
        });

        var criada = service.criar(dados);

        assertThat(criada.id()).isEqualTo(1L);
        assertThat(criada.tipo()).isEqualTo(TarefaDiariaTipo.MATERIA);
        assertThat(criada.entidadeId()).isEqualTo(10L);
        assertThat(criada.nome()).isEqualTo("Banco de Dados");
        assertThat(criada.categoria().id()).isEqualTo(1L);
        assertThat(criada.horarioPrevisto()).isEqualTo(LocalTime.of(19, 30));
        assertThat(criada.concluida()).isFalse();
    }

    @Test
    void deveCriarTarefaAvulsaComTituloLivre() {
        TarefaDiariaRequestDTO dados = dados(TarefaDiariaTipo.AVULSA, null);
        dados.setCategoriaId(null);
        dados.setTitulo("  Lavar roupa  ");
        when(tarefaRepository.save(any(TarefaDiaria.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var criada = service.criar(dados);

        assertThat(criada.tipo()).isEqualTo(TarefaDiariaTipo.AVULSA);
        assertThat(criada.entidadeId()).isNull();
        assertThat(criada.nome()).isEqualTo("Lavar roupa");
        assertThat(criada.categoria()).isNull();
    }

    @Test
    void naoDeveAceitarTarefaAvulsaSemTitulo() {
        TarefaDiariaRequestDTO dados = dados(TarefaDiariaTipo.AVULSA, null);

        assertThatThrownBy(() -> service.criar(dados))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("título");
    }

    @Test
    void deveResumirApenasACategoriaSolicitada() {
        Categoria concurso = categoria(1L, "CONCURSO");
        Materia materia = new Materia();
        materia.setId(10L);
        materia.setNome("Direito Administrativo");
        TarefaDiaria concluida = tarefa(1L, materia, concurso, true);
        TarefaDiaria pendente = tarefa(2L, materia, concurso, false);
        LocalDate data = LocalDate.of(2026, 12, 8);
        when(tarefaRepository.listarPorData(data, 1L)).thenReturn(List.of(pendente, concluida));

        var resumo = service.resumir(data, 1L);

        assertThat(resumo.total()).isEqualTo(2);
        assertThat(resumo.concluidas()).isEqualTo(1);
        assertThat(resumo.pendentes()).isEqualTo(1);
    }

    @Test
    void deveMarcarEDesmarcarTarefaManualmente() {
        Materia materia = new Materia();
        materia.setId(10L);
        materia.setNome("Economia");
        TarefaDiaria tarefa = tarefa(1L, materia, categoria(1L, "CONCURSO"), false);
        TarefaDiariaConclusaoDTO dados = new TarefaDiariaConclusaoDTO();
        dados.setConcluida(true);
        when(tarefaRepository.buscarDetalhada(1L)).thenReturn(Optional.of(tarefa));
        when(tarefaRepository.save(tarefa)).thenReturn(tarefa);

        var atualizada = service.atualizarConclusao(1L, dados).orElseThrow();

        assertThat(atualizada.concluida()).isTrue();
    }

    @Test
    void deveConcluirTarefasCorrespondentesAoRegistroNaMesmaCategoria() {
        Categoria concurso = categoria(1L, "CONCURSO");
        Materia materia = new Materia();
        materia.setId(10L);
        Projeto projeto = new Projeto();
        projeto.setId(20L);
        Material material = new Material();
        material.setId(30L);
        Registro registro = new Registro();
        registro.setCategoria(concurso);
        registro.setDataEstudo(LocalDate.of(2026, 12, 8));
        registro.setMateria(materia);
        registro.setProjeto(projeto);
        registro.setMaterial(material);
        when(tarefaRepository.concluirCorrespondentes(
                LocalDate.of(2026, 12, 8), 1L, 10L, 20L, 30L, null)).thenReturn(3);

        int quantidade = service.concluirPorRegistro(registro);

        assertThat(quantidade).isEqualTo(3);
        verify(tarefaRepository).concluirCorrespondentes(
                LocalDate.of(2026, 12, 8), 1L, 10L, 20L, 30L, null);
    }

    @Test
    void deveCriarTarefaDeBlocoDoPlanejamentoDaCategoria() {
        Categoria concurso = categoria(1L, "CONCURSO");
        Planejamento planejamento = new Planejamento();
        planejamento.setId(40L);
        planejamento.setNome("Planejamento TJ");
        planejamento.setCategoria(concurso);
        PlanejamentoGrupoMateria bloco = new PlanejamentoGrupoMateria();
        bloco.setId(50L);
        bloco.setNome("Direito Público");
        bloco.setPlanejamento(planejamento);
        TarefaDiariaRequestDTO dados = dados(TarefaDiariaTipo.BLOCO_MATERIAS, 50L);
        when(categoriaRepository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(concurso));
        when(grupoMateriaRepository.findByIdAndPlanejamentoAtivoTrue(50L))
                .thenReturn(Optional.of(bloco));
        when(tarefaRepository.save(any(TarefaDiaria.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        var criada = service.criar(dados);

        assertThat(criada.tipo()).isEqualTo(TarefaDiariaTipo.BLOCO_MATERIAS);
        assertThat(criada.nome()).isEqualTo("Direito Público");
        assertThat(criada.contexto()).isEqualTo("Planejamento TJ");
    }

    @Test
    void naoDeveAceitarMateriaDeOutraCategoria() {
        Categoria concurso = categoria(1L, "CONCURSO");
        Materia materia = new Materia();
        materia.setId(10L);
        materia.setNome("Banco de Dados");
        materia.getCategorias().add(categoria(2L, "TECNOLOGIA"));
        TarefaDiariaRequestDTO dados = dados(TarefaDiariaTipo.MATERIA, 10L);
        when(categoriaRepository.findByIdAndAtivoTrue(1L)).thenReturn(Optional.of(concurso));
        when(materiaRepository.findByIdAndAtivoTrue(10L)).thenReturn(Optional.of(materia));

        assertThatThrownBy(() -> service.criar(dados))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pertence");
    }

    @Test
    void naoDeveAceitarDadosIncompletos() {
        assertThatThrownBy(() -> service.criar(new TarefaDiariaRequestDTO()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    private TarefaDiariaRequestDTO dados(TarefaDiariaTipo tipo, Long entidadeId) {
        TarefaDiariaRequestDTO dados = new TarefaDiariaRequestDTO();
        dados.setCategoriaId(1L);
        dados.setData(LocalDate.of(2026, 12, 8));
        dados.setHorarioPrevisto(LocalTime.of(19, 30));
        dados.setTipo(tipo);
        dados.setEntidadeId(entidadeId);
        return dados;
    }

    private TarefaDiaria tarefa(
            Long id,
            Materia materia,
            Categoria categoria,
            boolean concluida) {
        TarefaDiaria tarefa = new TarefaDiaria();
        tarefa.setId(id);
        tarefa.setCategoria(categoria);
        tarefa.setData(LocalDate.of(2026, 12, 8));
        tarefa.setMateria(materia);
        tarefa.setConcluida(concluida);
        return tarefa;
    }

    private Categoria categoria(Long id, String nome) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        categoria.setCor("#2563EB");
        categoria.setAtivo(true);
        return categoria;
    }
}
