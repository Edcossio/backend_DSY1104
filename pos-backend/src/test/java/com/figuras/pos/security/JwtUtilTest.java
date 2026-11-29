package com.figuras.pos.security;

import static org.assertj.core.api.Assertions.assertThat;

import java.lang.reflect.Field;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;

import com.figuras.pos.config.JwtUtil;

class JwtUtilTest {

    private JwtUtil jwtUtil;

    @BeforeEach
    void setUp() throws Exception {
        jwtUtil = new JwtUtil();
        setPrivateField(jwtUtil, "secret", "MiClaveSecretaMuyLargaYSeguraParaJWTShinobi7PosBackend2024!@#$%^&*()");
        setPrivateField(jwtUtil, "jwtExpiration", 86400000L);
        setPrivateField(jwtUtil, "refreshExpiration", 604800000L);
        jwtUtil.init();
    }

    @Test
    void generateToken_debeCrearTokenValido() {
        User userDetails = new User(
                "jose@shinobi7.cl",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));

        String token = jwtUtil.generateToken(userDetails);

        assertThat(token).isNotNull();
        assertThat(token.split("\\.")).hasSize(3);
    }

    @Test
    void validateToken_debeValidarTokenCorrecto() {
        User userDetails = new User(
                "jose@shinobi7.cl",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));

        String token = jwtUtil.generateToken(userDetails);

        assertThat(jwtUtil.validateToken(token, userDetails)).isTrue();
    }

    @Test
    void validateToken_debeRechazarTokenExpirado() throws Exception {
        JwtUtil jwtUtilExpired = new JwtUtil();
        setPrivateField(jwtUtilExpired, "secret",
                "MiClaveSecretaMuyLargaYSeguraParaJWTShinobi7PosBackend2024!@#$%^&*()");
        setPrivateField(jwtUtilExpired, "jwtExpiration", -1000L);
        setPrivateField(jwtUtilExpired, "refreshExpiration", 604800000L);
        jwtUtilExpired.init();

        User userDetails = new User("test@test.cl", "pass", List.of());
        String expiredToken = jwtUtilExpired.generateToken(userDetails);

        assertThat(jwtUtilExpired.validateToken(expiredToken, userDetails)).isFalse();
    }

    @Test
    void extractRol_debeExtraerRolDelToken() {
        User userDetails = new User(
                "jose@shinobi7.cl",
                "password",
                List.of(new SimpleGrantedAuthority("ROLE_ADMINISTRADOR")));

        String token = jwtUtil.generateToken(userDetails);

        assertThat(jwtUtil.extractRol(token)).isEqualTo("ADMINISTRADOR");
    }

    @Test
    void generateRefreshToken_debeCrearTokenDiferente() {
        User userDetails = new User("test@test.cl", "pass", List.of());

        String accessToken = jwtUtil.generateToken(userDetails);
        String refreshToken = jwtUtil.generateRefreshToken(userDetails);

        assertThat(accessToken).isNotEqualTo(refreshToken);
    }

    private void setPrivateField(Object target, String fieldName, Object value) throws Exception {
        Field field = target.getClass().getDeclaredField(fieldName);
        field.setAccessible(true);
        field.set(target, value);
    }
}