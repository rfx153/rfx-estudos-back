package rfx_estudos.config;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import jakarta.servlet.DispatcherType;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.security.web.context.SecurityContextRepository;
import org.springframework.security.web.csrf.HttpSessionCsrfTokenRepository;

import rfx_estudos.security.CachedBasicAuthenticationProvider;
import rfx_estudos.security.CsrfAccessDeniedHandler;

@Configuration
public class SecurityConfig {

    private static final Set<String> CSRF_SAFE_METHODS = Set.of("GET", "HEAD", "TRACE", "OPTIONS");

    @Value("${app.frontend.urls:${app.frontend.url}}")
    private String frontendUrls;

    @Bean
    PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
    SecurityContextRepository securityContextRepository() {
        return new HttpSessionSecurityContextRepository();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
    AuthenticationProvider authenticationProvider(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder) {
        return new CachedBasicAuthenticationProvider(userDetailsService, passwordEncoder);
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "true")
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            AuthenticationProvider authenticationProvider,
            SecurityContextRepository securityContextRepository) throws Exception {
        HttpSessionCsrfTokenRepository csrfTokenRepository =
                new HttpSessionCsrfTokenRepository();
        http
                .authenticationProvider(authenticationProvider)
                .cors(Customizer.withDefaults())
                .exceptionHandling(exceptions -> exceptions.accessDeniedHandler(new CsrfAccessDeniedHandler()))
                .csrf(csrf -> csrf
                        .csrfTokenRepository(csrfTokenRepository)
                        .requireCsrfProtectionMatcher(request ->
                                request.getHeader("Authorization") == null
                                        && !CSRF_SAFE_METHODS.contains(request.getMethod())))
                .securityContext(context ->
                        context.securityContextRepository(securityContextRepository))
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.IF_REQUIRED))
                .authorizeHttpRequests(authorize -> authorize
                        // Mantém a exceção original quando o container encaminha a
                        // requisição para /error. Sem isto, qualquer erro interno era
                        // mascarado pela regra denyAll abaixo como um falso HTTP 403.
                        .dispatcherTypeMatchers(DispatcherType.ERROR).permitAll()
                        .requestMatchers("/error").permitAll()
                        .requestMatchers("/api/ping").permitAll()
                        .requestMatchers("/api/admin/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.POST,
                                "/api/tipos-material", "/api/tipos-material/**",
                                "/api/tipos-registro", "/api/tipos-registro/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT,
                                "/api/tipos-material", "/api/tipos-material/**",
                                "/api/tipos-registro", "/api/tipos-registro/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE,
                                "/api/tipos-material", "/api/tipos-material/**",
                                "/api/tipos-registro", "/api/tipos-registro/**").hasRole("ADMIN")
                        .requestMatchers("/api/auth/session").authenticated()
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().denyAll())
                .httpBasic(Customizer.withDefaults());
        return http.build();
    }

    @Bean
    @ConditionalOnProperty(prefix = "app.auth", name = "enabled", havingValue = "false", matchIfMissing = true)
    SecurityFilterChain openSecurityFilterChain(HttpSecurity http) throws Exception {
        http
                .cors(Customizer.withDefaults())
                .csrf(csrf -> csrf.disable())
                .authorizeHttpRequests(authorize -> authorize.anyRequest().permitAll());
        return http.build();
    }

    @Bean
    CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        configuration.setAllowedOriginPatterns(frontendOriginPatterns());
        configuration.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "OPTIONS"));
        configuration.setAllowedHeaders(List.of(
                "Authorization", "Content-Type", "X-CSRF-TOKEN"));
        configuration.setAllowCredentials(true);
        configuration.setMaxAge(3600L);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }

    private List<String> frontendOriginPatterns() {
        List<String> origens = new ArrayList<>();
        for (String frontendUrl : frontendUrls.split(",")) {
            String origem = frontendUrl.trim().replaceFirst("/+$", "");
            if (origem.isEmpty() || origens.contains(origem)) continue;
            origens.add(origem);

            String sufixoVercel = ".vercel.app";
            if (origem.startsWith("https://") && origem.endsWith(sufixoVercel)) {
                String projeto = origem.substring(0, origem.length() - sufixoVercel.length());
                String previews = projeto + "-*" + sufixoVercel;
                if (!origens.contains(previews)) origens.add(previews);
            }
        }
        return origens;
    }
}
