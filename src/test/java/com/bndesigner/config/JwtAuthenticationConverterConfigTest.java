package com.bndesigner.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationConverter;

class JwtAuthenticationConverterConfigTest {

    private final JwtAuthenticationConverterConfig config =
            new JwtAuthenticationConverterConfig();

    @Test
    void deveConverterRoleClienteEmAutoridadeSpring() {

        Jwt jwt = criarJwt("ROLE_CLIENTE");

        JwtAuthenticationConverter converter =
                config.jwtAuthenticationConverter();

        var authentication = converter.convert(jwt);

        assertEquals("cliente@email.com", authentication.getName());

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_CLIENTE")));
    }

    @Test
    void deveConverterRoleAdminEmAutoridadeSpring() {

        Jwt jwt = criarJwt("ROLE_ADMIN");

        JwtAuthenticationConverter converter =
                config.jwtAuthenticationConverter();

        var authentication = converter.convert(jwt);

        assertTrue(authentication.getAuthorities().stream()
                .anyMatch(authority ->
                        authority.getAuthority().equals("ROLE_ADMIN")));
    }

    private Jwt criarJwt(String role) {

        Instant agora = Instant.now();

        return Jwt.withTokenValue("token-teste")
                .header("alg", "HS256")
                .subject("cliente@email.com")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600))
                .claim("roles", List.of(role))
                .build();
    }
}