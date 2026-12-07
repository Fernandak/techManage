package com.techmanage.config;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;

@Configuration(proxyBeanMethods = false)
public class ApiSecurityConfig {
    private record Credential(String role, byte[] hash) {}

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http,
            @Value("${techmanage.api.reader-sha256:}") String reader,
            @Value("${techmanage.api.editor-sha256:}") String editor,
            @Value("${techmanage.api.admin-sha256:}") String admin) throws Exception {
        List<Credential> credentials = List.of(
                new Credential("API_READER", parseHash(reader)),
                new Credential("API_EDITOR", parseHash(editor)),
                new Credential("API_ADMIN", parseHash(admin)));
        if (reader.equals(editor) || reader.equals(admin) || editor.equals(admin))
            throw new IllegalArgumentException("API credential hashes must be distinct");
        return http
                // Only explicit bearer headers authenticate. No cookies, Basic or browser login.
                .csrf(AbstractHttpConfigurer::disable)
                .httpBasic(AbstractHttpConfigurer::disable)
                .formLogin(AbstractHttpConfigurer::disable)
                .logout(AbstractHttpConfigurer::disable)
                .requestCache(AbstractHttpConfigurer::disable)
                .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(e -> e
                        .authenticationEntryPoint((request,response,exception) -> {
                            response.setHeader("WWW-Authenticate","Bearer");
                            response.setStatus(401);
                        })
                        .accessDeniedHandler((request,response,exception) -> response.setStatus(403)))
                .authorizeHttpRequests(a -> a
                        .requestMatchers(HttpMethod.GET, "/api/users", "/api/users/page", "/api/users/{id}")
                        .hasAnyAuthority("API_READER","API_EDITOR","API_ADMIN")
                        .requestMatchers(HttpMethod.POST, "/api/users").hasAnyAuthority("API_EDITOR","API_ADMIN")
                        .requestMatchers(HttpMethod.PUT, "/api/users/{id}").hasAnyAuthority("API_EDITOR","API_ADMIN")
                        .requestMatchers(HttpMethod.DELETE, "/api/users/{id}").hasAuthority("API_ADMIN")
                        .anyRequest().denyAll())
                .addFilterBefore(new BearerFilter(credentials), UsernamePasswordAuthenticationFilter.class)
                .build();
    }

    private static byte[] parseHash(String value) {
        if (value == null || !value.matches("[0-9a-f]{64}"))
            throw new IllegalArgumentException("Configure three distinct lowercase SHA-256 API credential hashes");
        return HexFormat.of().parseHex(value);
    }

    private static final class BearerFilter extends OncePerRequestFilter {
        private final List<Credential> credentials;
        BearerFilter(List<Credential> credentials) { this.credentials = credentials; }

        @Override
        protected void doFilterInternal(HttpServletRequest request,HttpServletResponse response,
                                        FilterChain chain) throws ServletException, IOException {
            var headers = request.getHeaders("Authorization");
            String header = headers.hasMoreElements() ? headers.nextElement() : "";
            if (!headers.hasMoreElements() && header.matches("Bearer [0-9a-f]{64}")) {
                byte[] candidate = sha256(header.substring(7));
                String matched = null;
                for (Credential credential : credentials) {
                    if (MessageDigest.isEqual(credential.hash(),candidate)) matched = credential.role();
                }
                if (matched != null) {
                    var context = SecurityContextHolder.createEmptyContext();
                    context.setAuthentication(UsernamePasswordAuthenticationToken.authenticated(
                            matched,null,List.of(new SimpleGrantedAuthority(matched))));
                    SecurityContextHolder.setContext(context);
                }
            }
            chain.doFilter(request,response);
        }

        private static byte[] sha256(String token) {
            try {
                return MessageDigest.getInstance("SHA-256").digest(token.getBytes(StandardCharsets.US_ASCII));
            } catch (NoSuchAlgorithmException ex) {
                throw new IllegalStateException("SHA-256 unavailable",ex);
            }
        }
    }
}
