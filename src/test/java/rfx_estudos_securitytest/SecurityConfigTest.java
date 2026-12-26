package rfx_estudos_securitytest;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.options;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.any;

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
import org.springframework.http.HttpHeaders;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.test.context.ContextConfiguration;
import org.springframework.test.context.TestPropertySource;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MvcResult;

import rfx_estudos.config.SecurityConfig;
import rfx_estudos.controller.AuthController;
import rfx_estudos.controller.AssuntoController;
import rfx_estudos.controller.PingController;
import rfx_estudos.controller.UsuarioAdminController;
import rfx_estudos.domain.Usuario;
import rfx_estudos.domain.UsuarioRole;
import rfx_estudos.domain.Assunto;
import rfx_estudos.domain.Materia;
import rfx_estudos.repository.AssuntoRepository;
import rfx_estudos.repository.MateriaRepository;
import rfx_estudos.service.AssuntoService;
import rfx_estudos.security.UsuarioPrincipal;
import rfx_estudos.service.UsuarioAdminService;

@WebMvcTest(controllers = {AuthController.class, PingController.class, UsuarioAdminController.class, AssuntoController.class})
@ContextConfiguration(classes = SecurityConfigTest.TestApplication.class)
@Import({SecurityConfig.class, AuthController.class, PingController.class, UsuarioAdminController.class, AssuntoController.class})
@TestPropertySource(properties = {
        "app.auth.enabled=true",
        "app.frontend.url=https://rfx-estudos-front.vercel.app",
        "app.frontend.urls=https://rfx-estudos-front.vercel.app,https://rfx-estudos.vercel.app,http://localhost:4200"
})
class SecurityConfigTest {

    @SpringBootConfiguration
    @TestConfiguration(proxyBeanMethods = false)
    @EnableAutoConfiguration
    @EnableWebSecurity
    static class TestApplication {

        @Bean
        UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
            var administrador = UsuarioPrincipal.from(Usuario.criar(
                    "rafael",
                    passwordEncoder.encode("senha-segura"),
                    "Rafael",
                    UsuarioRole.ADMIN));
            String senhaUsuario = passwordEncoder.encode("senha-maria");
            return username -> switch (username) {
                case "rafael" -> administrador;
                case "maria" -> User.withUsername("maria")
                        .password(senhaUsuario)
                        .roles("USER")
                        .build();
                default -> throw new UsernameNotFoundException("Usuario nao encontrado");
            };
        }

        @Bean
        UsuarioAdminService usuarioAdminService() {
            return mock(UsuarioAdminService.class);
        }

        @Bean
        AssuntoRepository assuntoRepository() { return mock(AssuntoRepository.class); }

        @Bean
        AssuntoService assuntoService() { return mock(AssuntoService.class); }

        @Bean
        MateriaRepository materiaRepository() { return mock(MateriaRepository.class); }
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired private AssuntoService assuntoService;

    @Test
    void permiteUsuarioComumCriarAssuntoComSessaoECsrfValidos() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header("Authorization", basic("maria", "senha-maria")))
                .andExpect(status().isOk()).andReturn();
        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        String token = com.jayway.jsonpath.JsonPath.read(login.getResponse().getContentAsString(), "$.csrfToken");
        Materia materia = new Materia(); materia.setId(1L); materia.setNome("Português");
        Assunto assunto = new Assunto(); assunto.setId(2L); assunto.setNome("Interpretação"); assunto.setMateria(materia);
        when(assuntoService.salvarComMateria(any())).thenReturn(assunto);

        mockMvc.perform(post("/api/assuntos").session(session)
                        .header("X-CSRF-TOKEN", token)
                        .contentType("application/json")
                        .content("{\"nome\":\"Interpretação\",\"materiaId\":1}"))
                .andExpect(status().isOk()).andExpect(jsonPath("$.id").value(2));
    }

    @Test
    void cadastroSemSessaoRetornaNaoAutorizadoParaSolicitarNovoLogin() throws Exception {
        mockMvc.perform(post("/api/assuntos")
                        .header("X-CSRF-TOKEN", "token-de-sessao-anterior")
                        .contentType("application/json")
                        .content("{\"nome\":\"Interpretação\",\"materiaId\":1}"))
                .andExpect(status().isUnauthorized());
    }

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
    void deveCriarSessaoRestaurarNoReloadEEncerrarNoLogout() throws Exception {
        MvcResult login = mockMvc.perform(post("/api/auth/login")
                        .header("Authorization", basic("rafael", "senha-segura")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("rafael"))
                .andExpect(jsonPath("$.csrfToken").isNotEmpty())
                .andReturn();

        MockHttpSession session = (MockHttpSession) login.getRequest().getSession(false);
        String csrfToken = com.jayway.jsonpath.JsonPath.read(
                login.getResponse().getContentAsString(), "$.csrfToken");

        mockMvc.perform(get("/api/auth/session").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.username").value("rafael"));

        mockMvc.perform(post("/api/auth/logout").session(session))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.code").value("CSRF_INVALID"));

        mockMvc.perform(post("/api/auth/logout")
                        .session(session)
                        .header("X-CSRF-TOKEN", csrfToken))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/auth/session").session(session))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void deveRecusarSenhaIncorreta() throws Exception {
        mockMvc.perform(get("/api/auth/session")
                        .header("Authorization", basic("rafael", "senha-incorreta")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void devePermitirCorsDoDominioPrincipalEDosDeploymentsDoProjetoNaVercel() throws Exception {
        validarPreflight("https://rfx-estudos-front.vercel.app");
        validarPreflight("https://rfx-estudos-front-bx66wdhd9-rfx153.vercel.app");
        validarPreflight("https://rfx-estudos.vercel.app");
        validarPreflight("http://localhost:4200");
    }

    @Test
    void deveRecusarCorsDeOutroProjetoNaVercel() throws Exception {
        mockMvc.perform(options("/api/registros")
                        .header(HttpHeaders.ORIGIN, "https://outro-projeto.vercel.app")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                "authorization,content-type"))
                .andExpect(status().isForbidden());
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

    private void validarPreflight(String origem) throws Exception {
        mockMvc.perform(options("/api/registros")
                        .header(HttpHeaders.ORIGIN, origem)
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_METHOD, "POST")
                        .header(HttpHeaders.ACCESS_CONTROL_REQUEST_HEADERS,
                                "authorization,content-type"))
                .andExpect(status().isOk())
                .andExpect(header().string(HttpHeaders.ACCESS_CONTROL_ALLOW_ORIGIN, origem))
                .andExpect(header().string(
                        HttpHeaders.ACCESS_CONTROL_ALLOW_CREDENTIALS, "true"));
    }
}
