package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.LocalDate;
import java.util.List;
import jakarta.persistence.EntityManager;
import jakarta.persistence.TypedQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.security.UsuarioAtual;

class MetaConclusaoPrazosTest {
    private final EntityManager entityManager = mock(EntityManager.class);
    private final UsuarioAtual usuario = mock(UsuarioAtual.class);
    private final MetaConclusaoService metas = mock(MetaConclusaoService.class);
    private final MetaConclusaoPrazosService service = new MetaConclusaoPrazosService(
            entityManager, usuario, metas, new MetaConclusaoVinculosService(entityManager, usuario));
    private Projeto projeto;

    @BeforeEach
    @SuppressWarnings("unchecked")
    void prepararConsultas() {
        Categoria categoria = new Categoria(); categoria.setId(3L); categoria.setNome("Pesquisa");
        projeto = new Projeto(); projeto.setId(10L); projeto.setNome("Artigo"); projeto.setCategoria(categoria);
        projeto.setDataFim(LocalDate.of(2027, 2, 28));
        when(usuario.id()).thenReturn(7L);
        TypedQuery<Object[]> vazia = mock(TypedQuery.class);
        TypedQuery<Object[]> projetos = mock(TypedQuery.class);
        when(vazia.setParameter(anyString(), any())).thenReturn(vazia);
        when(projetos.setParameter(anyString(), any())).thenReturn(projetos);
        when(vazia.getResultList()).thenReturn(List.of());
        when(projetos.getResultList()).thenReturn(List.<Object[]>of(new Object[]{projeto, categoria, projeto.getDataFim()}));
        when(entityManager.createQuery(anyString(), eq(Object[].class))).thenAnswer(i ->
                ((String) i.getArgument(0)).contains(" from Projeto e") ? projetos : vazia);
    }

    @Test
    void mostraPrazoSemMetaSemCriarRegistros() {
        when(metas.listar(3L)).thenReturn(List.of());
        var prazos = service.listar(3L);
        assertThat(prazos).hasSize(1);
        assertThat(prazos.get(0).origem()).isEqualTo("Projeto");
        assertThat(prazos.get(0).metas()).isEmpty();
        verify(metas, never()).criar(any());
    }

    @Test
    void relacionaMetaComMesmoPrazoEmUmaLinha() {
        when(metas.listar(3L)).thenReturn(List.of(meta(projeto.getDataFim())));
        var prazos = service.listar(3L);
        assertThat(prazos).hasSize(1);
        assertThat(prazos.get(0).metas()).hasSize(1);
    }

    @Test
    void preservaOsDoisPrazosQuandoMetaEProjetoPossuemDatasDiferentes() {
        var prazoMeta = LocalDate.of(2027, 2, 20);
        when(metas.listar(3L)).thenReturn(List.of(meta(prazoMeta)));
        var prazos = service.listar(3L);
        assertThat(prazos).hasSize(2);
        assertThat(prazos).extracting(MetaConclusaoPrazoDTO::dataPrevista)
                .containsExactly(prazoMeta, projeto.getDataFim());
        assertThat(projeto.getDataFim()).isEqualTo(LocalDate.of(2027, 2, 28));
    }

    private MetaConclusaoDTO meta(LocalDate limite) {
        return new MetaConclusaoDTO(1L, "Concluir artigo", 3L, "Pesquisa", "#2563eb", null,
                LocalDate.of(2027, 1, 1), limite, false, MetaConclusaoVinculo.PROJETO, 10L,
                "Artigo", "Projeto", MetaConclusaoVinculo.PROJETO, 10L, "Artigo");
    }
}
