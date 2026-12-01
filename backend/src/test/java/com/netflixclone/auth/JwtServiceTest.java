package com.netflixclone.auth;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;

class JwtServiceTest {

    @Test
    void generatesAndExtractsUserId() {
        JwtService jwtService = new JwtService(
                "netflix-clone-local-dev-secret-key-change-in-production-256bits-long",
                60_000L
        );
        User user = new User();
        ReflectionTestUtils.setField(user, "id", 42L);
        user.setEmail("viewer@example.com");
        user.setRole("USER");

        String token = jwtService.generateToken(user);

        assertThat(token).isNotBlank();
        assertThat(jwtService.extractUserId(token)).isEqualTo(42L);
    }
}
