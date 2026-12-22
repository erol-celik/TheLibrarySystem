package com.library.backend.security;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.library.backend.entity.User;
import io.jsonwebtoken.ExpiredJwtException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.test.util.ReflectionTestUtils;

class JwtAuthenticationFilterTest {

    private final JwtService jwtService = new JwtService();
    private final UserDetailsServiceImpl users = mock(UserDetailsServiceImpl.class);
    private final JwtAuthenticationFilter filter = new JwtAuthenticationFilter(jwtService, users);
    private final MockFilterChain chain = new MockFilterChain();

    JwtAuthenticationFilterTest() {
        ReflectionTestUtils.setField(jwtService, "secretKey", "unit-test-only-key-that-is-longer-than-32-bytes");
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    @Test
    void invalidTokenIsTreatedAsAnonymous() {
        // The frontend sends its stored token with every request, login included.
        assertThatCode(() -> filter.doFilter(request("not-a-jwt"), new MockHttpServletResponse(), chain))
                .doesNotThrowAnyException();

        assertThat(chain.getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void validTokenAuthenticates() throws Exception {
        User user = user(false);

        filter.doFilter(request(jwtService.generateToken(user)), new MockHttpServletResponse(), chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication().getName()).isEqualTo(user.getEmail());
    }

    @Test
    void bannedUserLosesAccessImmediately() throws Exception {
        User user = user(true);

        filter.doFilter(request(jwtService.generateToken(user)), new MockHttpServletResponse(), chain);

        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    @Test
    void tokenExpiringDuringTheRequestIsTreatedAsAnonymous() throws Exception {
        JwtService expiring = mock(JwtService.class);
        when(expiring.extractUsername("token")).thenReturn("reader@example.test");
        when(expiring.isTokenValid(any(), any())).thenThrow(new ExpiredJwtException(null, null, "expired"));
        user(false);

        new JwtAuthenticationFilter(expiring, users)
                .doFilter(request("token"), new MockHttpServletResponse(), chain);

        assertThat(chain.getRequest()).isNotNull();
        assertThat(SecurityContextHolder.getContext().getAuthentication()).isNull();
    }

    private User user(boolean banned) {
        User user = new User();
        user.setEmail("reader@example.test");
        user.setBanned(banned);
        when(users.loadUserByUsername(user.getEmail())).thenReturn(user);
        return user;
    }

    private static MockHttpServletRequest request(String token) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/auth/login/user");
        request.addHeader("Authorization", "Bearer " + token);
        return request;
    }
}
