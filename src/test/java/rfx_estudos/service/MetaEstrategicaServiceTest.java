package rfx_estudos.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.MetaEstrategicaRepository;
import rfx_estudos.security.UsuarioAtual;

class MetaEstrategicaServiceTest {
    final MetaEstrategicaRepository repositorio = mock(MetaEstrategicaRepository.class);
    final CategoriaService categorias = mock(CategoriaService.class);
    final UsuarioAtual usuario = mock(UsuarioAtual.class);
    final MetaEstrategicaService service = new MetaEstrategicaService(repositorio, categorias, usuario);
    Categoria categoria;
    @BeforeEach void preparar() {
        categoria = new Categoria(); categoria.setId(3L); categoria.setNome("Pesquisa"); categoria.setCor("#2563eb");
        ReflectionTestUtils.setField(categoria, "usuarioId", 7L);
        when(usuario.id()).thenReturn(7L);
    }
    @Test void criaMaisDeUmaMetaNaMesmaCategoriaEPeriodoSemNumeroOuVinculo() {
        when(categorias.resolver(3L)).thenReturn(Optional.of(categoria));
        when(repositorio.save(any())).thenAnswer(i -> i.getArgument(0));
        var dados = dados(PeriodicidadeMetaEstrategica.TRIMESTRAL, LocalDate.of(2027, 4, 1));
        assertThat(service.criar(dados).status()).isEqualTo(StatusMetaEstrategica.NAO_INICIADA);
        assertThat(service.criar(dados).nome()).isEqualTo("Evoluir em pesquisa");
        verify(repositorio, times(2)).save(any());
    }
    @Test void validaReferenciaConformePeriodicidade() {
        assertThatThrownBy(() -> service.criar(dados(PeriodicidadeMetaEstrategica.TRIMESTRAL, LocalDate.of(2027, 5, 1))))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("período");
        assertThatThrownBy(() -> service.listar(PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2027, 2, 1), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(PeriodicidadeMetaEstrategica.SEMESTRAL.referenciaValida(LocalDate.of(2028, 7, 1))).isTrue();
        assertThat(PeriodicidadeMetaEstrategica.MENSAL.referenciaValida(LocalDate.of(2028, 2, 1))).isTrue();
        assertThat(PeriodicidadeMetaEstrategica.SEMESTRAL.referenciaValida(LocalDate.of(2028, 2, 1))).isFalse();
    }
    @Test void listaHistoricoDeUmPeriodoSemAlterarStatus() {
        MetaEstrategica meta = new MetaEstrategica(); meta.setCategoria(categoria); meta.setNome("Pesquisa");
        meta.setStatus(StatusMetaEstrategica.EM_ANDAMENTO); meta.setPeriodicidade(PeriodicidadeMetaEstrategica.ANUAL);
        meta.setPeriodoReferencia(LocalDate.of(2024, 1, 1));
        when(repositorio.listar(7L, PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2024, 1, 1), null)).thenReturn(List.of(meta));
        assertThat(service.listar(PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2024, 1, 1), null))
                .extracting(MetaEstrategicaDTO::status).containsExactly(StatusMetaEstrategica.EM_ANDAMENTO);
        verify(repositorio, never()).save(any());
    }
    @Test void impedeAlteracoesDeOutroUsuario() {
        when(repositorio.findByIdAndUsuarioId(99L, 7L)).thenReturn(Optional.empty());
        assertThat(service.atualizarStatus(99L, StatusMetaEstrategica.ALCANCADA)).isEmpty();
        assertThat(service.excluir(99L)).isFalse();
        verify(repositorio, never()).save(any());
        verify(repositorio, never()).delete(any());
    }
    @Test void rejeitaCategoriaDeOutroUsuario() {
        ReflectionTestUtils.setField(categoria, "usuarioId", 8L);
        when(categorias.resolver(3L)).thenReturn(Optional.of(categoria));
        assertThatThrownBy(() -> service.criar(dados(PeriodicidadeMetaEstrategica.MENSAL, LocalDate.of(2027, 1, 1))))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Categoria");
    }
    private MetaEstrategicaRequestDTO dados(PeriodicidadeMetaEstrategica p, LocalDate data) {
        return new MetaEstrategicaRequestDTO(" Evoluir em pesquisa ", null, 3L, p, data, null, null);
    }
}
