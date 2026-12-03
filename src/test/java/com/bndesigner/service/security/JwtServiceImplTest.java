package com.bndesigner.service.security;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.mockito.Mockito.doReturn;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import java.time.Instant;
import java.util.Base64;
import java.util.List;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;

import com.bndesigner.config.JwtConfig;
import com.bndesigner.service.security.impl.JwtServiceImpl;

class JwtServiceImplTest {

    private JwtServiceImpl jwtService;
    private JwtDecoder jwtDecoder;

    @BeforeEach
    void configurar() {

        String secret = Base64.getEncoder()
                .encodeToString(new byte[32]);

        JwtConfig jwtConfig = new JwtConfig(secret);

        SecretKey key = jwtConfig.jwtSecretKey();

        JwtEncoder jwtEncoder = jwtConfig.jwtEncoder(key);
        jwtDecoder = jwtConfig.jwtDecoder(key);

        jwtService = new JwtServiceImpl(jwtEncoder);

        org.springframework.test.util.ReflectionTestUtils
                .setField(jwtService, "jwtExpiration", 3600000L);
    }

    @Test
    void deveGerarTokenComDadosDoUsuarioAutenticado() {

        Authentication authentication = mock(Authentication.class);

        when(authentication.getName())
                .thenReturn("cliente@email.com");

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_CLIENTE")
        )).when(authentication).getAuthorities();

        String token = jwtService.gerarToken(authentication);

        assertNotNull(token);

        var jwt = jwtDecoder.decode(token);

        assertEquals("cliente@email.com", jwt.getSubject());
        assertEquals(
                List.of("ROLE_CLIENTE"),
                jwt.getClaimAsStringList("roles"));
    }

    @Test
    void deveDefinirDataDeEmissaoEExpiracao() {

        Authentication authentication = mock(Authentication.class);

        when(authentication.getName())
                .thenReturn("admin@email.com");

        doReturn(List.of(
                new SimpleGrantedAuthority("ROLE_ADMIN")
        )).when(authentication).getAuthorities();

        Instant inicio = Instant.now();

        String token = jwtService.gerarToken(authentication);

        var jwt = jwtDecoder.decode(token);

        assertNotNull(jwt.getIssuedAt());
        assertNotNull(jwt.getExpiresAt());

        assertEquals(
                3600,
                jwt.getExpiresAt().getEpochSecond()
                        - jwt.getIssuedAt().getEpochSecond());

        assertEquals("admin@email.com", jwt.getSubject());
    }
}