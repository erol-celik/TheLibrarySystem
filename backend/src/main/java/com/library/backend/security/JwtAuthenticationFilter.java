package com.library.backend.security; // Senin yeni paketin

import com.library.backend.security.JwtService;
import com.library.backend.security.UserDetailsServiceImpl; // Service paketinde bırakmıştık
import io.jsonwebtoken.JwtException;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.NonNull;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.authentication.WebAuthenticationDetailsSource;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsServiceImpl userDetailsService;

    @Override
    protected void doFilterInternal(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull FilterChain filterChain
    ) throws ServletException, IOException {

        // 1. İsteğin Başlığından (Header) Token'ı Al
        final String authHeader = request.getHeader("Authorization");

        // 2. Kontrol: Header boş mu veya "Bearer " ile başlamıyor mu?
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            // Token yoksa polisi çağırma, belki adam halka açık sayfaya (Login/Register) gidiyordur.
            // Kararı bir sonraki güvenlik duvarına bırak ve zinciri devam ettir.
            filterChain.doFilter(request, response);
            return;
        }

        // 3. Bozuk ya da süresi dolmuş token hata değildir: istek girişsiz sayılır. Aksi hâlde eski
        // token'ı saklayan tarayıcı yeniden giriş bile yapamaz.
        try {
            authenticate(authHeader.substring(7), request);
        } catch (JwtException | IllegalArgumentException | UsernameNotFoundException e) {
            SecurityContextHolder.clearContext();
        }

        // 4. İsteği devam ettir (Controller'a gitmesine izin ver)
        filterChain.doFilter(request, response);
    }

    private void authenticate(String jwt, HttpServletRequest request) {
        String userEmail = jwtService.extractUsername(jwt);
        if (userEmail == null || SecurityContextHolder.getContext().getAuthentication() != null) {
            return;
        }

        UserDetails userDetails = userDetailsService.loadUserByUsername(userEmail);
        // Askıya alınan kullanıcı, token'ının süresi dolmadan da erişimini kaybeder.
        if (!userDetails.isAccountNonLocked() || !jwtService.isTokenValid(jwt, userDetails)) {
            return;
        }

        UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                userDetails, null, userDetails.getAuthorities());
        authToken.setDetails(new WebAuthenticationDetailsSource().buildDetails(request));
        SecurityContextHolder.getContext().setAuthentication(authToken);
    }
}
