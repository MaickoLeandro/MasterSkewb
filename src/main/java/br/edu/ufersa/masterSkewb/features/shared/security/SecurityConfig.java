package br.edu.ufersa.masterSkewb.features.shared.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.CsrfConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final SecurityFilter securityFilter;

    public SecurityConfig(SecurityFilter securityFilter) {
        this.securityFilter = securityFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        return http
                .cors(cors -> cors.configurationSource(corsConfigurationSource()))
                .csrf(CsrfConfigurer<HttpSecurity>::disable)
                .sessionManagement(sm ->
                        sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(req -> {
                    req.requestMatchers(HttpMethod.OPTIONS, "/**").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/v1/auth/login").permitAll();
                    req.requestMatchers(HttpMethod.POST, "/api/v1/auth/register").permitAll();

                    req.requestMatchers(HttpMethod.GET, "/api/v1/auth").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos").permitAll();
                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos/{methodId}/casos").permitAll();
                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos/{methodId}").permitAll();
                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos/{methodId}/casos/{caseId}").permitAll();

                    req.requestMatchers(HttpMethod.POST, "/api/v1/metodos").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.PUT, "/api/v1/metodos/{methodId}/").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.DELETE, "/api/v1/metodos/{methodId}/").hasRole("ADMIN");

                    req.requestMatchers(HttpMethod.POST, "/api/v1/metodos/{methodId}/casos").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.PUT, "/api/v1/metodos/{methodId}/casos/{caseId}").hasRole("ADMIN");
                    req.requestMatchers(HttpMethod.DELETE, "/api/v1/metodos/{methodId}/casos/{caseId}").hasRole("ADMIN");

                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos/{methodId}/casos/{caseId}/algoritmos").permitAll();
                    req.requestMatchers(HttpMethod.GET, "/api/v1/metodos/{methodId}/casos/{caseId}/algoritmos/{algorithmId}").permitAll();

                    req.anyRequest().authenticated();
                })
                .addFilterBefore(
                        securityFilter,
                        UsernamePasswordAuthenticationFilter.class
                )
                .build();
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOrigins(List.of("http://localhost:5173"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "PATCH", "DELETE", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }

    @Bean
    public AuthenticationManager authenticationManager(
            AuthenticationConfiguration configuration) throws Exception {
        return configuration.getAuthenticationManager();
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }
}