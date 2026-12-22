package com.library.backend.security;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.password.PasswordEncoder;

class PasswordEncoderTest {

    private final PasswordEncoder encoder = new SecurityConfig(null, null).passwordEncoder();

    @Test
    void newPasswordsAreHashed() {
        String stored = encoder.encode("my-password");

        assertThat(stored).doesNotContain("my-password");
        assertThat(encoder.matches("my-password", stored)).isTrue();
        assertThat(encoder.matches("wrong", stored)).isFalse();
    }

    @Test
    void demoUsersFromDataSqlCanStillLogIn() {
        assertThat(encoder.matches("123", "{noop}123")).isTrue();
    }
}
