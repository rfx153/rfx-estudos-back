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
class PrazoCompartilhadoIntegrationTest {
    @Autowired UsuarioRepository usuarios;
    @Autowired CategoriaRepository categorias;
    @Autowired PlanejamentoRepository planejamentos;
    @Autowired MetaConclusaoService metas;
    @Autowired TransactionTemplate transacoes;
    @Autowired EntityManager entityManager;

    @BeforeEach void autenticar() {
        var usuario = usuarios.findAllByOrderByUsernameAsc().get(0);
        var principal = UsuarioPrincipal.from(usuario);
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, principal.getPassword(), principal.getAuthorities()));
    }
    @AfterEach void limpar() { SecurityContextHolder.clearContext(); }

    @Test void prazoDaOrigemPrevaleceEAlteracoesSeRefletemNosDoisLados() {
        transacoes.executeWithoutResult(status -> {
        Categoria categoria = new Categoria();
        categoria.setNome("Prazo " + UUID.randomUUID()); categoria.setAtivo(true); categoria.setCor("#2563EB");
        categoria = categorias.saveAndFlush(categoria);
        Planejamento planejamento = new Planejamento();
        planejamento.setNome("Planejamento " + UUID.randomUUID());
        planejamento.setCategoria(categoria);
        planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.ASSUNTOS);
        planejamento.setDataFimPrevista(LocalDate.of(2027, 3, 1));
        planejamento = planejamentos.saveAndFlush(planejamento);
        var pedido = new MetaConclusaoRequestDTO("Concluir", categoria.getId(), null,
                LocalDate.of(2026, 1, 1), LocalDate.of(2027, 4, 1), MetaConclusaoVinculo.PLANEJAMENTO, planejamento.getId());
        var meta = metas.criar(pedido);
        assertThat(meta.dataLimite()).isEqualTo(LocalDate.of(2027, 3, 1));
        entityManager.flush(); entityManager.clear();
        var alteracao = new MetaConclusaoRequestDTO("Concluir", categoria.getId(), null,
                pedido.dataInicio(), LocalDate.of(2027, 5, 1), pedido.tipoVinculo(), pedido.vinculoId());
        metas.atualizar(meta.id(), alteracao);
        entityManager.flush(); entityManager.clear();
        assertThat(planejamentos.findById(planejamento.getId()).orElseThrow().getDataFimPrevista())
                .isEqualTo(LocalDate.of(2027, 5, 1));
        planejamento = planejamentos.findById(planejamento.getId()).orElseThrow();
        planejamento.setDataFimPrevista(LocalDate.of(2027, 6, 1));
        planejamentos.saveAndFlush(planejamento);
        entityManager.clear();
        assertThat(metas.listar(categoria.getId()).get(0).dataLimite()).isEqualTo(LocalDate.of(2027, 6, 1));
        status.setRollbackOnly();
        });
    }

    @Test void metaCriaPrazoParaOrigemQueAindaNaoTinhaData() {
        transacoes.executeWithoutResult(status -> {
            Categoria categoria = new Categoria();
            categoria.setNome("Prazo " + UUID.randomUUID()); categoria.setAtivo(true); categoria.setCor("#2563EB");
            categoria = categorias.saveAndFlush(categoria);
            Planejamento planejamento = new Planejamento();
            planejamento.setNome("Plano " + UUID.randomUUID()); planejamento.setCategoria(categoria);
            planejamento.setModoAcompanhamento(PlanejamentoModoAcompanhamento.ASSUNTOS);
            planejamento = planejamentos.saveAndFlush(planejamento);
            var pedido = new MetaConclusaoRequestDTO("Concluir", categoria.getId(), null,
                    LocalDate.of(2026, 1, 1), LocalDate.of(2027, 4, 1), MetaConclusaoVinculo.PLANEJAMENTO, planejamento.getId());
            metas.criar(pedido);
            entityManager.flush(); entityManager.clear();
            assertThat(planejamentos.findById(planejamento.getId()).orElseThrow().getDataFimPrevista())
                    .isEqualTo(LocalDate.of(2027, 4, 1));
            status.setRollbackOnly();
        });
    }
}
