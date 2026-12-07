package com.ulix11.cyberinsight_explorer.security;

import com.ulix11.cyberinsight_explorer.dto.ErroApiDto;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Locale;
import org.springframework.context.MessageSource;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.provisioning.InMemoryUserDetailsManager;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.web.servlet.LocaleResolver;
import tools.jackson.databind.ObjectMapper;

/**
 * Configuração de segurança HTTP Basic com usuários em memória ({@code USER} e {@code ADMIN})
 * e respostas JSON localizadas para erros {@code 401} e {@code 403}.
 */
@Configuration
public class SecurityConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public UserDetailsService userDetailsService(PasswordEncoder passwordEncoder) {
        UserDetails user = User.builder()
                .username("user")
                .password(passwordEncoder.encode("user123"))
                .roles("USER")
                .build();
        UserDetails admin = User.builder()
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .roles("USER", "ADMIN")
                .build();
        return new InMemoryUserDetailsManager(user, admin);
    }

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            MessageSource messageSource,
            LocaleResolver localeResolver,
            ObjectMapper objectMapper) throws Exception {
        AuthenticationEntryPoint entryPoint = (request, response, authException) ->
                escreverErroJson(
                        request,
                        response,
                        HttpStatus.UNAUTHORIZED,
                        "erro.autenticacao",
                        messageSource,
                        localeResolver,
                        objectMapper);

        AccessDeniedHandler deniedHandler = (request, response, accessDeniedException) ->
                escreverErroJson(
                        request,
                        response,
                        HttpStatus.FORBIDDEN,
                        "erro.autorizacao",
                        messageSource,
                        localeResolver,
                        objectMapper);

        return http
                .csrf(AbstractHttpConfigurer::disable)
                .sessionManagement(session ->
                        session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/",
                                "/index.html",
                                "/swagger-ui.html",
                                "/swagger-ui/**",
                                "/v3/api-docs/**")
                        .permitAll()
                        .requestMatchers(HttpMethod.POST, "/api/ataques/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/ataques/**").hasRole("ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/ataques/**").hasRole("ADMIN")
                        .requestMatchers("/api/**").authenticated()
                        .anyRequest().permitAll())
                .httpBasic(basic -> basic.authenticationEntryPoint(entryPoint))
                .exceptionHandling(ex -> ex
                        .authenticationEntryPoint(entryPoint)
                        .accessDeniedHandler(deniedHandler))
                .build();
    }

    private static void escreverErroJson(
            HttpServletRequest request,
            HttpServletResponse response,
            HttpStatus status,
            String codigoMensagem,
            MessageSource messageSource,
            LocaleResolver localeResolver,
            ObjectMapper objectMapper) throws IOException {
        Locale locale = localeResolver.resolveLocale(request);
        String titulo = messageSource.getMessage("erro.titulo." + status.value(), null, locale);
        String mensagem = messageSource.getMessage(codigoMensagem, null, locale);

        ErroApiDto erro = new ErroApiDto(
                LocalDateTime.now(),
                status.value(),
                titulo,
                mensagem,
                request.getRequestURI(),
                List.of());

        response.setStatus(status.value());
        response.setCharacterEncoding(StandardCharsets.UTF_8.name());
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.getWriter().write(objectMapper.writeValueAsString(erro));
    }
}
