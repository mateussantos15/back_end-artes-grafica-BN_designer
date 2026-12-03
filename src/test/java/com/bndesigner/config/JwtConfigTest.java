package com.bndesigner.config;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.Base64;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.security.oauth2.jwt.JwsHeader;

class JwtConfigTest {

    private final String secret = Base64.getEncoder()
            .encodeToString(new byte[32]);

    private final JwtConfig jwtConfig = new JwtConfig(secret);

    @Test
    void deveCriarChaveSecretaCom256Bits() {

        SecretKey key = jwtConfig.jwtSecretKey();

        assertNotNull(key);
        assertEquals("HmacSHA256", key.getAlgorithm());
        assertEquals(32, key.getEncoded().length);
    }

    @Test
    void deveRejeitarChaveComMenosDe256Bits() {

        String chaveFraca = Base64.getEncoder()
                .encodeToString(new byte[16]);

        JwtConfig config = new JwtConfig(chaveFraca);

        assertThrows(
                IllegalArgumentException.class,
                config::jwtSecretKey
        );
    }

    @Test
    void deveCriarJwtEncoder() {

        JwtEncoder encoder = jwtConfig.jwtEncoder(
                jwtConfig.jwtSecretKey());

        assertNotNull(encoder);
    }

    @Test
    void deveCriarJwtDecoder() {

        JwtDecoder decoder = jwtConfig.jwtDecoder(
                jwtConfig.jwtSecretKey());

        assertNotNull(decoder);
    }

    @Test
    void deveAssinarEValidarTokenJwt() {

        SecretKey key = jwtConfig.jwtSecretKey();

        JwtEncoder encoder = jwtConfig.jwtEncoder(key);
        JwtDecoder decoder = jwtConfig.jwtDecoder(key);

        Instant agora = Instant.now();

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .subject("usuario@teste.com")
                .issuedAt(agora)
                .expiresAt(agora.plusSeconds(3600))
                .build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256)
                .build();

        String token = encoder.encode(
                JwtEncoderParameters.from(header, claims))
                .getTokenValue();

        var jwt = decoder.decode(token);

        assertNotNull(token);
        assertEquals("usuario@teste.com", jwt.getSubject());
    }
}