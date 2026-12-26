package rfx_estudos.service;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.util.UUID;
import jakarta.persistence.EntityManager;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;
import rfx_estudos.app.AppApplication;
import rfx_estudos.domain.*;
import rfx_estudos.dto.*;
import rfx_estudos.repository.*;
import rfx_estudos.security.UsuarioPrincipal;

@SpringBootTest(classes = AppApplication.class)
class MetaEstrategicaIntegrationTest {
    @Autowired UsuarioRepository usuarios;
    @Autowired CategoriaRepository categorias;
    @Autowired MetaEstrategicaService metas;
    @Autowired TransactionTemplate transacoes;
    @Autowired EntityManager entityManager;
    @BeforeEach void autenticar() {
        var principal = UsuarioPrincipal.from(usuarios.findAllByOrderByUsernameAsc().get(0));
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, principal.getPassword(), principal.getAuthorities()));
    }
    @AfterEach void limpar() { SecurityContextHolder.clearContext(); }
    @Test void criaConsultaEditaEAtualizaStatusSemReiniciarHistorico() {
        transacoes.executeWithoutResult(status -> {
            Categoria categoria = new Categoria();
            categoria.setNome("Pesquisa " + UUID.randomUUID()); categoria.setAtivo(true); categoria.setCor("#2563EB");
            categoria = categorias.saveAndFlush(categoria);
            var dados = new MetaEstrategicaRequestDTO("Pesquisa científica", "Descrição", categoria.getId(),
                    PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2024, 1, 1), null, "Observação");
            var primeira = metas.criar(dados);
            var segunda = metas.criar(dados);
            entityManager.flush(); entityManager.clear();
            assertThat(metas.listar(PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2024, 1, 1), categoria.getId())).hasSize(2);
            assertThat(metas.listar(PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2025, 1, 1), null))
                    .extracting(MetaEstrategicaDTO::id).doesNotContain(primeira.id(), segunda.id());
            metas.atualizarStatus(primeira.id(), StatusMetaEstrategica.EM_ANDAMENTO);
            entityManager.flush(); entityManager.clear();
            assertThat(metas.listar(PeriodicidadeMetaEstrategica.ANUAL, LocalDate.of(2024, 1, 1), null))
                    .filteredOn(m -> m.id().equals(primeira.id())).extracting(MetaEstrategicaDTO::status)
                    .containsExactly(StatusMetaEstrategica.EM_ANDAMENTO);
            assertThat(metas.excluir(segunda.id())).isTrue();
            status.setRollbackOnly();
        });
    }
    @Test void outroUsuarioNaoConsultaNemAlteraMeta() {
        var usuarioInicial = (UsuarioPrincipal) SecurityContextHolder.getContext().getAuthentication().getPrincipal();
        var outro = transacoes.execute(status -> usuarios.saveAndFlush(Usuario.criar(
                "estrategia-" + UUID.randomUUID(), "hash-teste", "Outro", UsuarioRole.USER)));
        var outraCategoria = transacoes.execute(status -> {
            Categoria categoria = new Categoria();
            categoria.setNome("Pesquisa " + UUID.randomUUID()); categoria.setAtivo(true); categoria.setCor("#2563EB");
            return categorias.saveAndFlush(categoria).getId();
        });
        var meta = metas.criar(new MetaEstrategicaRequestDTO("Privada", null, outraCategoria,
                PeriodicidadeMetaEstrategica.TRIMESTRAL, LocalDate.of(2027, 4, 1), null, null));
        try {
            var principal = UsuarioPrincipal.from(outro);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    principal, principal.getPassword(), principal.getAuthorities()));
            assertThat(metas.listar(PeriodicidadeMetaEstrategica.TRIMESTRAL, LocalDate.of(2027, 4, 1), null))
                    .extracting(MetaEstrategicaDTO::id).doesNotContain(meta.id());
            assertThat(metas.atualizarStatus(meta.id(), StatusMetaEstrategica.ALCANCADA)).isEmpty();
            assertThat(metas.excluir(meta.id())).isFalse();
        } finally {
            var principal = UsuarioPrincipal.from(outro);
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    principal, principal.getPassword(), principal.getAuthorities()));
            transacoes.executeWithoutResult(status -> categorias.findAll().forEach(categorias::delete));
            SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                    usuarioInicial, usuarioInicial.getPassword(), usuarioInicial.getAuthorities()));
            metas.excluir(meta.id());
            transacoes.executeWithoutResult(status -> categorias.deleteById(outraCategoria));
            SecurityContextHolder.clearContext();
            transacoes.executeWithoutResult(status -> usuarios.deleteById(outro.getId()));
        }
    }
}
