package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Projeto;
import rfx_estudos.domain.ProjetoEtapa;
import rfx_estudos.domain.ProjetoHora;
import rfx_estudos.domain.ProjetoTarefa;
import rfx_estudos.dto.ProjetoDTO;
import rfx_estudos.dto.ProjetoEtapaDTO;
import rfx_estudos.dto.ProjetoRequestDTO;
import rfx_estudos.dto.ProjetoReordenacaoDTO;
import rfx_estudos.dto.ProjetoRegistroLeituraLinha;
import rfx_estudos.dto.ProjetoTarefaRequestDTO;
import rfx_estudos.repository.*;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {
    @Mock ProjetoRepository projetoRepository;
    @Mock ProjetoEtapaRepository etapaRepository;
    @Mock ProjetoTarefaRepository tarefaRepository;
    @Mock ProjetoHoraRepository horaRepository;
    @Mock ProjetoEtapaHistoricoRepository historicoRepository;
    @Mock ProjetoLinkRepository linkRepository;
    @Mock ProjetoObservacaoRepository observacaoRepository;
    @Mock MateriaRepository materiaRepository;
    @Mock MaterialRepository materialRepository;
    @Mock CategoriaService categoriaService;
    @Mock PlanejamentoRepository planejamentoRepository;
    @Mock RegistroRepository registroRepository;
    @Mock UsuarioAtual usuarioAtual;
    @InjectMocks ProjetoService service;

    @Test
    void deveCriarProjetoNaCategoriaComMateriasRelacionadas() {
        Categoria categoria = categoria(3L, "TECNOLOGIA");
        Materia materia = new Materia(); materia.setId(8L); materia.setNome("Arquitetura");
        when(categoriaService.resolver(3L)).thenReturn(Optional.of(categoria));
        when(materiaRepository.findByIdAndAtivoTrue(8L)).thenReturn(Optional.of(materia));
        when(materiaRepository.existsByIdAndCategoriasId(8L, 3L)).thenReturn(true);
        when(projetoRepository.save(any(Projeto.class))).thenAnswer(i -> { Projeto p = i.getArgument(0); p.setId(1L); return p; });
        prepararAgregadosVazios(1L);

        ProjetoDTO criado = service.criar(new ProjetoRequestDTO(3L, "Aplicação", "Entregar MVP",
                LocalDate.of(2026, 12, 1), LocalDate.of(2026, 12, 20), "EM_ANDAMENTO", "ALTA", List.of(8L), List.of(), List.of()));

        assertThat(criado.categoria()).isSameAs(categoria);
        assertThat(criado.materias()).containsExactly(materia);
        assertThat(criado.status()).isEqualTo("EM_ANDAMENTO");
    }

    @Test
    void naoDeveRelacionarMateriaDeOutraCategoria() {
        Categoria categoria = categoria(3L, "TECNOLOGIA");
        Materia materia = new Materia(); materia.setId(8L);
        when(categoriaService.resolver(3L)).thenReturn(Optional.of(categoria));
        when(materiaRepository.findByIdAndAtivoTrue(8L)).thenReturn(Optional.of(materia));
        when(materiaRepository.existsByIdAndCategoriasId(8L, 3L)).thenReturn(false);

        assertThatThrownBy(() -> service.criar(new ProjetoRequestDTO(3L, "Aplicação", null,
                null, null, null, null, List.of(8L), List.of(), List.of())))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("não pertence");
    }

    @Test
    void deveCalcularProgressoETempoDoProjeto() {
        Projeto projeto = new Projeto(); projeto.setId(1L); projeto.setNome("Projeto");
        projeto.setCategoria(categoria(1L, "CONCURSO"));
        ProjetoEtapa concluida = etapa(10L, projeto, 1); concluida.setStatus("CONCLUIDA");
        ProjetoEtapa pendente = etapa(20L, projeto, 2); pendente.setStatus("NAO_INICIADA");
        ProjetoHora hora = new ProjetoHora(); hora.setProjeto(projeto); hora.setMinutos(95); hora.setData(LocalDate.now());
        var registro = horaRegistro(1L, 65);
        when(projetoRepository.findAllByOrderByDataFimAscNomeAsc()).thenReturn(List.of(projeto));
        when(etapaRepository.findByProjetoIdInOrderByProjetoIdAscOrdemAsc(List.of(1L)))
                .thenReturn(List.of(concluida, pendente));
        when(tarefaRepository.findByEtapaIdInOrderByEtapaIdAscOrdemAsc(List.of(10L, 20L)))
                .thenReturn(List.of());
        when(horaRepository.findByProjetoIdInOrderByProjetoIdAscDataDescCriadoEmDesc(List.of(1L)))
                .thenReturn(List.of(hora));
        when(usuarioAtual.id()).thenReturn(7L);
        when(registroRepository.listarRegistrosDosProjetos(List.of(1L), 7L))
                .thenReturn(List.of(registro));

        ProjetoDTO resumo = service.listar(null, null, null, null, null).get(0);

        assertThat(resumo.progresso()).isEqualTo(50);
        assertThat(resumo.minutosRegistros()).isEqualTo(65);
        assertThat(resumo.totalMinutos()).isEqualTo(160);
        verify(etapaRepository, never()).findByProjetoIdOrderByOrdemAsc(1L);
        verify(horaRepository, never()).findByProjetoIdOrderByDataDescCriadoEmDesc(1L);
        verify(registroRepository).listarRegistrosDosProjetos(List.of(1L), 7L);
    }

    @Test
    void naoDeveAlterarCategoriaDeProjetoComRegistrosVinculados() {
        Projeto projeto = new Projeto();
        projeto.setId(1L);
        projeto.setNome("Projeto");
        projeto.setCategoria(categoria(1L, "CONCURSO"));
        Categoria tecnologia = categoria(3L, "TECNOLOGIA");
        ProjetoRequestDTO alteracao = new ProjetoRequestDTO(
                3L, "Projeto", null, null, null, null, null,
                List.of(), List.of(), List.of());

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(categoriaService.resolver(3L)).thenReturn(Optional.of(tecnologia));
        when(registroRepository.existsByProjetoId(1L)).thenReturn(true);

        assertThatThrownBy(() -> service.atualizar(1L, alteracao))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("registros");
    }

    @Test
    void deveExcluirEtapaECompactarOrdensSemViolarRestricaoPositiva() {
        Projeto projeto = projeto(1L);
        ProjetoEtapa removida = etapa(20L, projeto, 2);
        ProjetoEtapa primeira = etapa(10L, projeto, 1);
        ProjetoEtapa terceira = etapa(30L, projeto, 3);
        List<List<Integer>> ordensTemporarias = capturarOrdensTemporarias();

        when(etapaRepository.findByIdAndProjetoId(20L, 1L)).thenReturn(Optional.of(removida));
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(1L))
                .thenReturn(List.of(primeira, terceira));
        prepararAgregadosVaziosExcetoEtapas(1L);

        ProjetoDTO atualizado = service.excluirEtapa(1L, 20L).orElseThrow();

        assertThat(ordensTemporarias).containsExactly(List.of(4, 5));
        assertThat(atualizado.etapas()).extracting(ProjetoEtapaDTO::ordem).containsExactly(1, 2);
    }

    @Test
    void deveReordenarEtapasUsandoSomenteOrdensTemporariasPositivas() {
        Projeto projeto = projeto(1L);
        ProjetoEtapa primeira = etapa(10L, projeto, 1);
        ProjetoEtapa segunda = etapa(20L, projeto, 2);
        List<List<Integer>> ordensTemporarias = capturarOrdensTemporarias();

        when(projetoRepository.findById(1L)).thenReturn(Optional.of(projeto));
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(1L))
                .thenReturn(List.of(primeira, segunda));
        prepararAgregadosVaziosExcetoEtapas(1L);

        ProjetoDTO atualizado = service.reordenarEtapas(
                1L, new ProjetoReordenacaoDTO(List.of(20L, 10L))).orElseThrow();

        assertThat(ordensTemporarias).containsExactly(List.of(3, 4));
        assertThat(atualizado.etapas())
                .filteredOn(etapa -> etapa.id().equals(20L))
                .extracting(ProjetoEtapaDTO::ordem)
                .containsExactly(1);
        assertThat(atualizado.etapas())
                .filteredOn(etapa -> etapa.id().equals(10L))
                .extracting(ProjetoEtapaDTO::ordem)
                .containsExactly(2);
    }

    @Test
    void devePreencherDataDeConclusaoAoConcluirTarefaDoProjeto() {
        Projeto projeto = projeto(1L);
        ProjetoEtapa etapa = etapa(10L, projeto, 1);
        when(etapaRepository.findByIdAndProjetoId(10L, 1L)).thenReturn(Optional.of(etapa));
        when(tarefaRepository.findFirstByEtapaIdOrderByOrdemDesc(10L)).thenReturn(Optional.empty());
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(1L)).thenReturn(List.of(etapa));
        prepararAgregadosVaziosExcetoEtapas(1L);

        service.adicionarTarefa(1L, 10L, new ProjetoTarefaRequestDTO(
                "Publicar entrega", "Enviar versão final", LocalDate.of(2026, 12, 20), "CONCLUIDA"));

        ArgumentCaptor<ProjetoTarefa> tarefa = ArgumentCaptor.forClass(ProjetoTarefa.class);
        verify(tarefaRepository).save(tarefa.capture());
        assertThat(tarefa.getValue().getNome()).isEqualTo("Publicar entrega");
        assertThat(tarefa.getValue().getOrdem()).isEqualTo(1);
        assertThat(tarefa.getValue().getConcluidaEm()).isNotNull();
    }

    private void prepararAgregadosVazios(Long id) {
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(id)).thenReturn(List.of());
        when(horaRepository.findByProjetoIdOrderByDataDescCriadoEmDesc(id)).thenReturn(List.of());
        when(linkRepository.findByProjetoIdOrderByTituloAsc(id)).thenReturn(List.of());
        when(observacaoRepository.findByProjetoIdOrderByCriadoEmDesc(id)).thenReturn(List.of());
        when(historicoRepository.findByProjetoIdOrderByConcluidaEmDesc(id)).thenReturn(List.of());
        when(usuarioAtual.id()).thenReturn(7L);
        when(registroRepository.listarRegistrosDosProjetos(List.of(id), 7L)).thenReturn(List.of());
    }

    private void prepararAgregadosVaziosExcetoEtapas(Long id) {
        when(horaRepository.findByProjetoIdOrderByDataDescCriadoEmDesc(id)).thenReturn(List.of());
        when(linkRepository.findByProjetoIdOrderByTituloAsc(id)).thenReturn(List.of());
        when(observacaoRepository.findByProjetoIdOrderByCriadoEmDesc(id)).thenReturn(List.of());
        when(historicoRepository.findByProjetoIdOrderByConcluidaEmDesc(id)).thenReturn(List.of());
        when(usuarioAtual.id()).thenReturn(7L);
        when(registroRepository.listarRegistrosDosProjetos(List.of(id), 7L)).thenReturn(List.of());
    }

    private List<List<Integer>> capturarOrdensTemporarias() {
        List<List<Integer>> ordens = new ArrayList<>();
        doAnswer(invocacao -> {
            List<ProjetoEtapa> etapas = invocacao.getArgument(0);
            ordens.add(etapas.stream().map(ProjetoEtapa::getOrdem).toList());
            return etapas;
        }).when(etapaRepository).saveAllAndFlush(anyList());
        return ordens;
    }

    private Projeto projeto(Long id) {
        Projeto projeto = new Projeto();
        projeto.setId(id);
        projeto.setNome("Projeto");
        projeto.setCategoria(categoria(1L, "CONCURSO"));
        return projeto;
    }

    private ProjetoEtapa etapa(Long id, Projeto projeto, int ordem) {
        ProjetoEtapa etapa = new ProjetoEtapa();
        etapa.setId(id);
        etapa.setProjeto(projeto);
        etapa.setNome("Etapa " + ordem);
        etapa.setStatus("NAO_INICIADA");
        etapa.setOrdem(ordem);
        return etapa;
    }

    private Categoria categoria(Long id, String nome) {
        Categoria categoria = new Categoria(); categoria.setId(id); categoria.setNome(nome); return categoria;
    }

    private ProjetoRegistroLeituraLinha horaRegistro(Long projetoId, int minutos) {
        ProjetoRegistroLeituraLinha registro = mock(ProjetoRegistroLeituraLinha.class);
        when(registro.getId()).thenReturn(50L);
        when(registro.getProjetoId()).thenReturn(projetoId);
        when(registro.getTempoEstudado())
                .thenReturn(java.time.LocalTime.of(minutos / 60, minutos % 60));
        return registro;
    }
}
