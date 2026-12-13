package com.example;

import com.example.config.TokenService;
import com.nimbusds.jose.jwk.source.ImmutableSecret;
import org.junit.jupiter.api.Test;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    @Test
    void issuedTokenCarriesSubjectRolesAndExpiry() {
        SecretKey key = new SecretKeySpec(
                "test-secret-at-least-32-bytes-long!!".getBytes(StandardCharsets.UTF_8), "HmacSHA256");
        TokenService tokens = new TokenService(new NimbusJwtEncoder(new ImmutableSecret<>(key)));
        JwtDecoder decoder = NimbusJwtDecoder.withSecretKey(key).build();

        String token = tokens.issue(UsernamePasswordAuthenticationToken.authenticated(
                "buyer", null, List.of(new SimpleGrantedAuthority("ROLE_BUYER"))));

        Jwt jwt = decoder.decode(token);
        assertEquals("buyer", jwt.getSubject());
        assertEquals(List.of("BUYER"), jwt.getClaimAsStringList("roles"));
        assertTrue(jwt.getExpiresAt().isAfter(Instant.now()));
    }
}