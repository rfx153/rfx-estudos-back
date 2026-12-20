package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.lenient;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Planejamento;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.PlanejamentoModoAcompanhamento;
import rfx_estudos.domain.Projeto;
import rfx_estudos.dto.PlanejamentoDestinoRegistroLinhaDTO;
import rfx_estudos.repository.AssuntoRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoItemRepository;
import rfx_estudos.repository.PlanejamentoGrupoAssuntoRepository;
import rfx_estudos.repository.PlanejamentoGrupoMateriaRepository;
import rfx_estudos.repository.PlanejamentoItemEtapaRepository;
import rfx_estudos.repository.PlanejamentoMateriaRepository;
import rfx_estudos.repository.PlanejamentoRepository;
import rfx_estudos.repository.RegistroRepository;
import rfx_estudos.repository.TipoRegistroRepository;
import rfx_estudos.repository.ProjetoRepository;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class PlanejamentoServiceTest {

    @Mock private PlanejamentoRepository planejamentoRepository;
    @Mock private PlanejamentoMateriaRepository planejamentoMateriaRepository;
    @Mock private PlanejamentoGrupoAssuntoRepository planejamentoGrupoAssuntoRepository;
    @Mock private PlanejamentoGrupoMateriaRepository planejamentoGrupoMateriaRepository;
    @Mock private PlanejamentoGrupoAssuntoItemRepository planejamentoGrupoAssuntoItemRepository;
    @Mock private PlanejamentoItemEtapaRepository planejamentoItemEtapaRepository;
    @Mock private MateriaRepository materiaRepository;
    @Mock private AssuntoRepository assuntoRepository;
    @Mock private TipoRegistroRepository tipoRegistroRepository;
    @Mock private RegistroRepository registroRepository;
    @Mock private ProjetoRepository projetoRepository;
    @Mock private CategoriaService categoriaService;
    @Mock private UsuarioAtual usuarioAtual;
    @Mock private PlanejamentoDestinoRegistroLinhaDTO linha;

    @InjectMocks private PlanejamentoService service;

    @BeforeEach
    void configurarCategoriaPadrao() {
        Categoria concurso = new Categoria();
        concurso.setId(1L);
        concurso.setNome("CONCURSO");
        lenient().when(categoriaService.resolver(null)).thenReturn(Optional.of(concurso));
        lenient().when(usuarioAtual.id()).thenReturn(99L);
    }

    @Test
    void deveListarDestinosComUmaUnicaConsulta() {
        when(planejamentoRepository.existsByIdAndAtivoTrue(1L)).thenReturn(true);
        when(planejamentoMateriaRepository.buscarDestinosRegistro(1L, 2L, 3L, 99L))
                .thenReturn(List.of(linha));
        when(linha.getPlanejamentoMateriaId()).thenReturn(10L);
        when(linha.getEtapaId()).thenReturn(20L);
        when(linha.getPlanejamentoNome()).thenReturn("Plano");
        when(linha.getMateriaNome()).thenReturn("Português");

        var destinos = service.listarDestinosRegistro(1L, 2L, 3L).orElseThrow();

        assertThat(destinos).singleElement().satisfies(destino -> {
            assertThat(destino.planejamentoMateriaId()).isEqualTo(10L);
            assertThat(destino.etapaId()).isEqualTo(20L);
            assertThat(destino.materiaNome()).isEqualTo("Português");
        });
        verify(planejamentoRepository).existsByIdAndAtivoTrue(1L);
        verify(planejamentoMateriaRepository).buscarDestinosRegistro(1L, 2L, 3L, 99L);
        verifyNoInteractions(
                assuntoRepository,
                planejamentoGrupoAssuntoItemRepository,
                planejamentoItemEtapaRepository);
    }

    @Test
    void deveExcluirPlanejamentoLogicamente() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(1L);
        planejamento.setAtivo(true);
        when(planejamentoRepository.findByIdAndAtivoTrue(1L))
                .thenReturn(Optional.of(planejamento));

        boolean excluido = service.excluir(1L);

        assertThat(excluido).isTrue();
        assertThat(planejamento.getAtivo()).isFalse();
        verify(planejamentoRepository).save(planejamento);
        verify(planejamentoRepository, never()).delete(planejamento);
    }

    @Test
    void deveListarSomentePlanejamentosAtivosPorPadrao() {
        Planejamento planejamento = new Planejamento();
        when(planejamentoRepository.findByAtivoTrueOrderByNomeAsc())
                .thenReturn(List.of(planejamento));

        assertThat(service.listarTodos(null, false)).containsExactly(planejamento);

        verify(planejamentoRepository).findByAtivoTrueOrderByNomeAsc();
        verify(planejamentoRepository, never()).findAllByOrderByNomeAsc();
    }

    @Test
    void deveForcarPlanejamentoNovoComoAtivo() {
        Planejamento planejamento = new Planejamento();
        planejamento.setId(99L);
        planejamento.setAtivo(false);
        when(planejamentoRepository.save(planejamento)).thenReturn(planejamento);

        service.criar(planejamento);

        assertThat(planejamento.getId()).isNull();
        assertThat(planejamento.getAtivo()).isTrue();
        assertThat(planejamento.getModoAcompanhamento())
                .isEqualTo(PlanejamentoModoAcompanhamento.ASSUNTOS);
    }

    @Test
    void deveCriarPlanejamentoOrientadoAoProjetoDaMesmaCategoria() {
        Categoria concurso = new Categoria();
        concurso.setId(1L);
        concurso.setNome("CONCURSO");
        Projeto projeto = new Projeto();
        projeto.setId(20L);
        projeto.setCategoria(concurso);
        Projeto referencia = new Projeto();
        referencia.setId(20L);
        Planejamento planejamento = new Planejamento();
        planejamento.setProjeto(referencia);
        planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.PROJETO);

        when(projetoRepository.findById(20L)).thenReturn(Optional.of(projeto));
        when(planejamentoRepository.save(planejamento)).thenAnswer(invocacao -> {
            planejamento.setId(30L);
            return planejamento;
        });

        Planejamento criado = service.criar(planejamento);

        assertThat(criado.getProjeto()).isSameAs(projeto);
        assertThat(projeto.getPlanejamentos()).contains(criado);
        verify(projetoRepository).save(projeto);
    }

    @Test
    void deveExigirProjetoNoAcompanhamentoPorProjeto() {
        Planejamento planejamento = new Planejamento();
        planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.PROJETO);

        assertThatThrownBy(() -> service.criar(planejamento))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Escolha um projeto");
    }
}
