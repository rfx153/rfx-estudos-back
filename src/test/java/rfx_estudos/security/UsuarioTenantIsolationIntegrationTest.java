package rfx_estudos.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.transaction.support.TransactionTemplate;

import rfx_estudos.app.AppApplication;
import rfx_estudos.domain.Categoria;
import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.repository.CategoriaRepository;
import rfx_estudos.repository.UsuarioRepository;

@SpringBootTest(classes = AppApplication.class)
class UsuarioTenantIsolationIntegrationTest {

    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private CategoriaRepository categoriaRepository;
    @Autowired private TransactionTemplate transactionTemplate;

    @AfterEach
    void limparAutenticacao() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void deveIsolarLeituraEPermitirMesmoNomeEmUsuariosDiferentes() {
        Usuario administrador = transactionTemplate.execute(status ->
                usuarioRepository.findAllByOrderByUsernameAsc().get(0));
        Usuario segundoUsuario = transactionTemplate.execute(status ->
                usuarioRepository.saveAndFlush(Usuario.criar(
                        "isolamento-" + UUID.randomUUID(),
                        "hash-teste",
                        "Usuario de isolamento",
                        UsuarioRole.USER)));

        String nomeCategoria = "MESMO NOME " + UUID.randomUUID();
        Categoria categoriaAdministrador = null;
        Categoria categoriaSegundoUsuario = null;
        try {
            autenticar(administrador);
            categoriaAdministrador = transactionTemplate.execute(status ->
                    salvarCategoria(nomeCategoria));
            Long categoriaAdministradorId = categoriaAdministrador.getId();

            autenticar(segundoUsuario);
            Optional<Categoria> categoriaDoOutroUsuario = transactionTemplate.execute(status ->
                    categoriaRepository.findById(categoriaAdministradorId));
            assertThat(categoriaDoOutroUsuario).isEmpty();
            List<Categoria> categoriasIniciais = transactionTemplate.execute(status ->
                    categoriaRepository.findAllByOrderByNomeAsc());
            assertThat(categoriasIniciais)
                    .extracting(Categoria::getNome)
                    .containsExactly("CONCURSO");
            categoriaSegundoUsuario = transactionTemplate.execute(status ->
                    salvarCategoria(nomeCategoria));

            Long categoriaSegundoId = categoriaSegundoUsuario.getId();
            List<Categoria> categoriasSegundoUsuario = transactionTemplate.execute(status ->
                    categoriaRepository.findAllByOrderByNomeAsc());
            assertThat(categoriasSegundoUsuario)
                    .extracting(Categoria::getId)
                    .contains(categoriaSegundoId)
                    .doesNotContain(categoriaAdministradorId);

            autenticar(administrador);
            Optional<Categoria> categoriaSegundoVistaPeloAdmin = transactionTemplate.execute(status ->
                    categoriaRepository.findById(categoriaSegundoId));
            assertThat(categoriaSegundoVistaPeloAdmin).isEmpty();
        } finally {
            autenticar(segundoUsuario);
            transactionTemplate.executeWithoutResult(status ->
                    categoriaRepository.findAll().forEach(categoriaRepository::delete));
            if (categoriaAdministrador != null) {
                autenticar(administrador);
                Long id = categoriaAdministrador.getId();
                transactionTemplate.executeWithoutResult(status ->
                        categoriaRepository.deleteById(id));
            }
            SecurityContextHolder.clearContext();
            Long usuarioId = segundoUsuario.getId();
            transactionTemplate.executeWithoutResult(status ->
                    usuarioRepository.deleteById(usuarioId));
        }
    }

    private Categoria salvarCategoria(String nome) {
        Categoria categoria = new Categoria();
        categoria.setNome(nome);
        categoria.setAtivo(true);
        categoria.setCor("#2563EB");
        return categoriaRepository.saveAndFlush(categoria);
    }

    private void autenticar(Usuario usuario) {
        UsuarioPrincipal principal = UsuarioPrincipal.from(usuario);
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(
                        principal, principal.getPassword(), principal.getAuthorities()));
    }
}
