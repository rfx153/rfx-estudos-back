package rfx_estudos_securitytest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;

import java.nio.charset.StandardCharsets;
import java.util.Base64;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.SpringBootConfiguration;
import org.springframework.boot.autoconfigure.EnableAutoConfiguration;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Import;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;

import rfx_estudos.config.SecurityConfig;
import rfx_estudos.controller.AuthController;
import rfx_estudos.controller.PingController;
import rfx_estudos.controller.UsuarioAdminController;
import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.security.UsuarioPrincipal;
import rfx_estudos.service.UsuarioAdminService;

@WebMvcTest(controllers = {AuthController.class, PingController.class, UsuarioAdminController.class})
@ContextConfiguration(classes = SecurityConfigTest.TestApplication.class)
@Import({SecurityConfig.class, AuthController.class, PingController.class, UsuarioAdminController.class})
@TestPropertySource(properties = {
        "app.auth.enabled=true",
        "app.frontend.url=http://localhost:4200"
})
class SecurityConfigTest {

    @SpringBootConfiguration
    @TestConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EnableWebSecurity
    static class TestApplication {

        @Bean
        UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
            return new InMemoryUserDetailsManager(
                    UsuarioPrincipal.from(Usuario.criar(
                            "rafael",
                            passwordEncoder.encode("senha-segura"),
                            "Rafael",
                            UsuarioRole.ADMIN)),
                    User.withUsername("maria")
                            .password(passwordEncoder.encode("senha-maria"))
                            .roles("USER")
                            .build());
        }

        @Bean
        UsuarioAdminService usuarioAdminService() {
            return mock(UsuarioAdminService.class);
        }
    }

    @Autowired
    private MockMvc mockMvc;

    @Test
    void deveManterPingPublico() throws Exception {
        mockMvc.perform(get("/api/ping"))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRecusarSessaoSemCredenciais() throws Exception {
        mockMvc.perform(get("/api/auth/session"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveAutenticarComCredenciaisConfiguradas() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                        .header("Authorization", basic("rafael", "senha-segura")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("rafael"))
                .andExpect(jsonPath("$.nome").value("Rafael"))
                .andExpect(jsonPath("$.role").value("ADMIN"));
    }

    @Test
    void deveRecusarSenhaIncorreta() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                        .header("Authorization", basic("rafael", "senha-incorreta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirAdministracaoDeUsuariosSomenteParaAdmin() throws Exception {
        mockMvc.perform(get("/api/admin/usuarios")
                        .header("Authorization", basic("maria", "senha-maria")))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/usuarios")
                        .header("Authorization", basic("rafael", "senha-segura")))
                .andExpect(status().isOk());
    }

    @Test
    void deveImpedirUsuarioComumDeAlterarTabelasGlobais() throws Exception {
        mockMvc.perform(post("/api/tipos-registro")
                        .header("Authorization", basic("maria", "senha-maria")))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/tipos-material")
                        .header("Authorization", basic("maria", "senha-maria")))
                .andExpect(status().isForbidden());
    }

    private String basic(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
