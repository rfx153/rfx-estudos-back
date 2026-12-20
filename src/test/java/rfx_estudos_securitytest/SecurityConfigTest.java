package rfx_estudos_securitytest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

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

@WebMvcTest(controllers = {AuthController.class, PingController.class})
@ContextConfiguration(classes = SecurityConfigTest.TestApplication.class)
@Import({SecurityConfig.class, AuthController.class, PingController.class})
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
                    User.withUsername("rafael")
                            .password(passwordEncoder.encode("senha-segura"))
                            .roles("ADMIN")
                            .build());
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
                .andExpect(jsonPath("$.username").value("rafael"));
    }

    @Test
    void deveRecusarSenhaIncorreta() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                        .header("Authorization", basic("rafael", "senha-incorreta")))
                .andExpect(status().isUnauthorized());
    }

    private String basic(String username, String password) {
        String credentials = username + ":" + password;
        return "Basic " + Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
    }
}
