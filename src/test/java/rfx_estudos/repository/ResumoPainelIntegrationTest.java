package rfx_estudos.repository;

import static org.assertj.core.api.Assertions.assertThat;
import java.time.LocalDate;
import java.util.UUID;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;
import rfx_estudos.app.AppApplication;
import rfx_estudos.controller.RegistroController;
import rfx_estudos.security.UsuarioPrincipal;

@SpringBootTest(classes = AppApplication.class)
class ResumoPainelIntegrationTest {
    @Autowired UsuarioRepository usuarios;
    @Autowired RegistroController controller;
    @Autowired TransactionTemplate transacoes;
    @Autowired JdbcTemplate jdbc;
    private Long usuarioId;

    @BeforeEach void autenticar() {
        var principal = UsuarioPrincipal.from(usuarios.findAllByOrderByUsernameAsc().get(0));
        usuarioId = principal.getId();
        SecurityContextHolder.getContext().setAuthentication(new UsernamePasswordAuthenticationToken(
                principal, principal.getPassword(), principal.getAuthorities()));
    }
    @AfterEach void limpar() { SecurityContextHolder.clearContext(); }

    @Test void somaSomenteSemanaEMesPorCategoriaEUsuario() {
        transacoes.executeWithoutResult(status -> {
            Long categoria = jdbc.queryForObject("select id from categorias where usuario_fk = ? order by id limit 1", Long.class, usuarioId);
            Long outroUsuario = jdbc.queryForObject("insert into usuarios(username, senha_hash, nome) values (?, 'x', 'Outro') returning id",
                    Long.class, "painel-" + UUID.randomUUID());
            Long outraCategoria = jdbc.queryForObject("select id from categorias where usuario_fk = ? limit 1", Long.class, outroUsuario);
            inserir(usuarioId, categoria, "2027-03-01", "01:00:59");
            inserir(usuarioId, categoria, "2027-03-07", "00:30:00");
            inserir(usuarioId, categoria, "2027-03-15", "02:00:00");
            inserir(usuarioId, categoria, "2027-02-28", "03:00:00");
            inserir(usuarioId, categoria, "2027-04-01", "04:00:00");
            inserir(outroUsuario, outraCategoria, "2027-03-02", "05:00:00");

            var linhas = controller.resumirPainel(LocalDate.of(2027, 3, 1));
            assertThat(linhas).hasSize(1);
            assertThat(linhas.get(0).categoriaId()).isEqualTo(categoria);
            assertThat(linhas.get(0).minutosSemana()).isEqualTo(90);
            assertThat(linhas.get(0).minutosMes()).isEqualTo(210);
            var viradaDoMes = controller.resumirPainel(LocalDate.of(2027, 3, 31));
            assertThat(viradaDoMes.get(0).minutosSemana()).isEqualTo(240);
            assertThat(viradaDoMes.get(0).minutosMes()).isEqualTo(210);
            status.setRollbackOnly();
        });
    }
    private void inserir(Long usuario, Long categoria, String data, String tempo) {
        jdbc.update("insert into registros(usuario_fk, categoria_fk, data_estudo, tempo_estudado) values (?, ?, ?::date, ?::time)",
                usuario, categoria, data, tempo);
    }
}
