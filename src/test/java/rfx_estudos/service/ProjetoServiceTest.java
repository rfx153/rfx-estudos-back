package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Materia;
import rfx_estudos.domain.Projeto;
import rfx_estudos.domain.ProjetoEtapa;
import rfx_estudos.domain.ProjetoHora;
import rfx_estudos.dto.ProjetoDTO;
import rfx_estudos.dto.ProjetoRequestDTO;
import rfx_estudos.repository.*;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {
    @Mock ProjetoRepository projetoRepository;
    @Mock ProjetoEtapaRepository etapaRepository;
    @Mock ProjetoHoraRepository horaRepository;
    @Mock ProjetoEtapaHistoricoRepository historicoRepository;
    @Mock ProjetoLinkRepository linkRepository;
    @Mock ProjetoObservacaoRepository observacaoRepository;
    @Mock MateriaRepository materiaRepository;
    @Mock MaterialRepository materialRepository;
    @Mock CategoriaService categoriaService;
    @Mock PlanejamentoRepository planejamentoRepository;
    @Mock RegistroRepository registroRepository;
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
        ProjetoEtapa concluida = new ProjetoEtapa(); concluida.setStatus("CONCLUIDA"); concluida.setOrdem(1);
        ProjetoEtapa pendente = new ProjetoEtapa(); pendente.setStatus("NAO_INICIADA"); pendente.setOrdem(2);
        ProjetoHora hora = new ProjetoHora(); hora.setMinutos(95); hora.setData(LocalDate.now());
        when(projetoRepository.findAllByOrderByDataFimAscNomeAsc()).thenReturn(List.of(projeto));
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(1L)).thenReturn(List.of(concluida, pendente));
        when(horaRepository.findByProjetoIdOrderByDataDescCriadoEmDesc(1L)).thenReturn(List.of(hora));
        when(linkRepository.findByProjetoIdOrderByTituloAsc(1L)).thenReturn(List.of());
        when(observacaoRepository.findByProjetoIdOrderByCriadoEmDesc(1L)).thenReturn(List.of());
        when(historicoRepository.findByProjetoIdOrderByConcluidaEmDesc(1L)).thenReturn(List.of());
        when(registroRepository.findByProjetoIdOrderByDataEstudoDescIdDesc(1L)).thenReturn(List.of(horaRegistro(65)));

        ProjetoDTO resumo = service.listar(null, null, null, null, null).get(0);

        assertThat(resumo.progresso()).isEqualTo(50);
        assertThat(resumo.minutosRegistros()).isEqualTo(65);
        assertThat(resumo.totalMinutos()).isEqualTo(160);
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

    private void prepararAgregadosVazios(Long id) {
        when(etapaRepository.findByProjetoIdOrderByOrdemAsc(id)).thenReturn(List.of());
        when(horaRepository.findByProjetoIdOrderByDataDescCriadoEmDesc(id)).thenReturn(List.of());
        when(linkRepository.findByProjetoIdOrderByTituloAsc(id)).thenReturn(List.of());
        when(observacaoRepository.findByProjetoIdOrderByCriadoEmDesc(id)).thenReturn(List.of());
        when(historicoRepository.findByProjetoIdOrderByConcluidaEmDesc(id)).thenReturn(List.of());
        when(registroRepository.findByProjetoIdOrderByDataEstudoDescIdDesc(id)).thenReturn(List.of());
    }

    private Categoria categoria(Long id, String nome) {
        Categoria categoria = new Categoria(); categoria.setId(id); categoria.setNome(nome); return categoria;
    }

    private rfx_estudos.domain.Registro horaRegistro(int minutos) {
        var registro = new rfx_estudos.domain.Registro();
        registro.setTempoEstudado(java.time.LocalTime.of(minutos / 60, minutos % 60));
        return registro;
    }
}
