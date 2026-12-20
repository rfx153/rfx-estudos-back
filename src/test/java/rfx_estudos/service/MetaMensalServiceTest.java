package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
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
import rfx_estudos.domain.MetaMensal;
import rfx_estudos.dto.MetaMensalDTO;
import rfx_estudos.repository.MetaMensalRepository;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class MetaMensalServiceTest {

    @Mock private MetaMensalRepository metaMensalRepository;
    @Mock private MetaMensalRepository.ResumoMetaMensalProjection resumoProjection;
    @Mock private CategoriaService categoriaService;
    @Mock private UsuarioAtual usuarioAtual;

    @InjectMocks private MetaMensalService service;

    @Test
    void deveManterCorDaCategoriaNoResumoMesmoQuandoElaEstaInativa() {
        LocalDate mes = LocalDate.of(2027, 1, 1);
        when(usuarioAtual.id()).thenReturn(1L);
        when(metaMensalRepository.resumir(mes, null, 1L)).thenReturn(List.of(resumoProjection));
        when(resumoProjection.getCategoriaCor()).thenReturn("#8B5CF6");

        var resumo = service.resumir(mes, null);

        assertThat(resumo).singleElement()
                .extracting(item -> item.categoriaCor())
                .isEqualTo("#8B5CF6");
    }

    @Test
    void deveCriarMetaMensalNaCategoriaInformada() {
        Categoria trabalho = categoria(4L, "TRABALHO");
        MetaMensalDTO dados = dados(4L, LocalDate.of(2027, 1, 1), 6000);

        when(categoriaService.resolver(4L)).thenReturn(Optional.of(trabalho));
        when(metaMensalRepository.findByCategoriaIdAndMesReferencia(
                4L, LocalDate.of(2027, 1, 1))).thenReturn(Optional.empty());
        when(metaMensalRepository.save(any(MetaMensal.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        MetaMensal criada = service.criar(dados).orElseThrow();

        assertThat(criada.getCategoria()).isSameAs(trabalho);
        assertThat(criada.getMesReferencia()).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(criada.getMetaMinutos()).isEqualTo(6000);
    }

    @Test
    void deveClassificarComoSemCategoriaQuandoCategoriaNaoForInformada() {
        Categoria semCategoria = categoria(5L, "SEM CATEGORIA");
        MetaMensalDTO dados = dados(null, LocalDate.of(2027, 2, 1), 2400);
        when(categoriaService.resolver(null)).thenReturn(Optional.of(semCategoria));
        when(metaMensalRepository.findByCategoriaIdAndMesReferencia(
                5L, LocalDate.of(2027, 2, 1))).thenReturn(Optional.empty());
        when(metaMensalRepository.save(any(MetaMensal.class)))
                .thenAnswer(invocacao -> invocacao.getArgument(0));

        MetaMensal criada = service.criar(dados).orElseThrow();

        assertThat(criada.getCategoria()).isSameAs(semCategoria);
    }

    @Test
    void naoDeveAceitarDiaDiferenteDoPrimeiroComoMesDeReferencia() {
        MetaMensalDTO dados = dados(4L, LocalDate.of(2027, 1, 15), 6000);

        assertThat(service.criar(dados)).isEmpty();
        verify(metaMensalRepository, never()).save(any());
    }

    @Test
    void naoDeveDuplicarMetaDaMesmaCategoriaNoMesmoMes() {
        Categoria trabalho = categoria(4L, "TRABALHO");
        MetaMensalDTO dados = dados(4L, LocalDate.of(2027, 1, 1), 6000);
        MetaMensal existente = new MetaMensal();

        when(categoriaService.resolver(4L)).thenReturn(Optional.of(trabalho));
        when(metaMensalRepository.findByCategoriaIdAndMesReferencia(
                4L, LocalDate.of(2027, 1, 1))).thenReturn(Optional.of(existente));

        assertThat(service.criar(dados)).isEmpty();
        verify(metaMensalRepository, never()).save(any());
    }

    private MetaMensalDTO dados(Long categoriaId, LocalDate mes, int minutos) {
        MetaMensalDTO dados = new MetaMensalDTO();
        dados.setCategoriaId(categoriaId);
        dados.setMesReferencia(mes);
        dados.setMetaMinutos(minutos);
        return dados;
    }

    private Categoria categoria(Long id, String nome) {
        Categoria categoria = new Categoria();
        categoria.setId(id);
        categoria.setNome(nome);
        return categoria;
    }
}
