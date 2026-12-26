package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.MetaConclusaoRepository;
import rfx_estudos.security.UsuarioAtual;

@ExtendWith(MockitoExtension.class)
class MetaConclusaoServiceTest {
    @Mock MetaConclusaoRepository repository;
    @Mock CategoriaService categoriaService;
    @Mock UsuarioAtual usuarioAtual;
    @Mock EntityManager entityManager;
    MetaConclusaoService service;

    @BeforeEach
    void criarService() {
        service = new MetaConclusaoService(repository, categoriaService, usuarioAtual,
                new MetaConclusaoVinculosService(entityManager, usuarioAtual));
    }

    @Test
    void criaMetaSemPrazoOuVinculoComUmaColunaDeConclusao() {
        prepararCategoria();
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));

        var criada = service.criar(dados(null, MetaConclusaoVinculo.SEM_VINCULO, null));

        assertThat(criada.nome()).isEqualTo("Concluir o artigo");
        assertThat(criada.concluida()).isFalse();
        assertThat(criada.dataLimite()).isNull();
        assertThat(criada.vinculoId()).isNull();
    }

    @Test
    void permiteCadastrarPrazoAnteriorAoInicioGeradoDaMeta() {
        prepararCategoria();
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));
        var criada = service.criar(dados(LocalDate.of(2026, 12, 24), null, null));
        assertThat(criada.dataLimite()).isEqualTo(LocalDate.of(2026, 12, 24));
    }

    @Test
    void rejeitaCategoriaDeOutroUsuario() {
        Categoria categoria = prepararCategoria();
        ReflectionTestUtils.setField(categoria, "usuarioId", 9L);
        assertThatThrownBy(() -> service.criar(dados(null, null, null)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("Categoria");
        verify(repository, never()).save(any());
    }

    @Test
    void rejeitaVinculoQueNaoPertenceAoUsuarioOuCategoria() {
        prepararCategoria();
        prepararConsultaVazia();
        assertThatThrownBy(() -> service.criar(dados(null, MetaConclusaoVinculo.PROJETO, 22L)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("vínculo");
        verify(repository, never()).save(any());
    }

    @Test
    void rejeitaTipoDeVinculoSemItemSelecionado() {
        prepararCategoria();
        assertThatThrownBy(() -> service.criar(dados(null, MetaConclusaoVinculo.MATERIAL, null)))
                .isInstanceOf(IllegalArgumentException.class).hasMessageContaining("vínculo");
    }

    @Test
    void editaDescricaoSemDesfazerConclusao() {
        prepararCategoria();
        MetaConclusao meta = meta();
        meta.setConcluida(true);
        when(repository.findByIdAndUsuarioId(10L, 7L)).thenReturn(Optional.of(meta));
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));

        var atualizada = service.atualizar(10L, dados(null, null, null)).orElseThrow();

        assertThat(atualizada.concluida()).isTrue();
        assertThat(atualizada.descricao()).isEqualTo("Revisar e finalizar");
    }

    @Test
    void permiteConcluirEReabrirMetaAtrasada() {
        MetaConclusao meta = meta();
        meta.setDataLimite(LocalDate.of(2026, 12, 25));
        when(usuarioAtual.id()).thenReturn(7L);
        when(repository.findByIdAndUsuarioId(10L, 7L)).thenReturn(Optional.of(meta));
        when(repository.save(any())).thenAnswer(invocacao -> invocacao.getArgument(0));

        assertThat(service.atualizarConclusao(10L, new MetaConclusaoStatusDTO(true))
                .orElseThrow().concluida()).isTrue();
        assertThat(service.atualizarConclusao(10L, new MetaConclusaoStatusDTO(false))
                .orElseThrow().concluida()).isFalse();
    }

    @Test
    void naoAlteraOuRemoveMetaDeOutroUsuario() {
        when(usuarioAtual.id()).thenReturn(7L);
        when(repository.findByIdAndUsuarioId(10L, 7L)).thenReturn(Optional.empty());
        assertThat(service.atualizarConclusao(10L, new MetaConclusaoStatusDTO(true))).isEmpty();
        assertThat(service.excluir(10L)).isFalse();
        verify(repository, never()).save(any());
        verify(repository, never()).delete(any());
    }

    private Categoria prepararCategoria() {
        Categoria categoria = categoria();
        when(usuarioAtual.id()).thenReturn(7L);
        when(categoriaService.resolver(3L)).thenReturn(Optional.of(categoria));
        return categoria;
    }

    @SuppressWarnings("unchecked")
    private void prepararConsultaVazia() {
        TypedQuery<Projeto> query = mock(TypedQuery.class);
        when(entityManager.createQuery(anyString(), eq(Projeto.class))).thenReturn(query);
        when(query.setParameter(anyString(), any())).thenReturn(query);
        when(query.getResultList()).thenReturn(List.of());
    }

    private MetaConclusaoRequestDTO dados(LocalDate limite, MetaConclusaoVinculo tipo, Long vinculoId) {
        return new MetaConclusaoRequestDTO(" Concluir o artigo ", 3L, "Revisar e finalizar",
                LocalDate.of(2026, 12, 25), limite, tipo, vinculoId);
    }

    private Categoria categoria() {
        Categoria categoria = new Categoria();
        categoria.setId(3L);
        categoria.setNome("Pesquisa");
        ReflectionTestUtils.setField(categoria, "usuarioId", 7L);
        return categoria;
    }

    private MetaConclusao meta() {
        MetaConclusao meta = new MetaConclusao();
        meta.setId(10L);
        meta.setNome("Concluir o artigo");
        meta.setCategoria(categoria());
        meta.setDataInicio(LocalDate.of(2026, 12, 25));
        return meta;
    }
}
