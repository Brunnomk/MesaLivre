package com.brunno.mesalivre.security;

import com.brunno.mesalivre.repository.UsuarioRepository;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;

@Component
@RequiredArgsConstructor
public class JwtAuthFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UsuarioRepository usuarioRepository;

    @Override
    protected void doFilterInternal(
            HttpServletRequest request,
            HttpServletResponse response,
            FilterChain filterChain
    ) throws ServletException, IOException {
        String header = request.getHeader("Authorization");

        if (header != null && header.startsWith("Bearer ")) {
            String token = header.substring(7);
            if (jwtService.tokenValido(token) && SecurityContextHolder.getContext().getAuthentication() == null) {
                Claims claims = jwtService.extrairClaims(token);
                String email = claims.getSubject();
                String perfil = claims.get("perfil", String.class);
                Number uidNumber = claims.get("uid", Number.class);
                Number restauranteIdNumber = claims.get("restauranteId", Number.class);

                Long uid = uidNumber != null ? uidNumber.longValue() : null;
                Long restauranteId = restauranteIdNumber != null ? restauranteIdNumber.longValue() : null;

                if (email != null && usuarioRepository.existsByEmail(email)) {
                    List<SimpleGrantedAuthority> authorities = perfil != null
                            ? List.of(new SimpleGrantedAuthority("ROLE_" + perfil))
                            : List.of();

                    AuthenticatedUser principal = new AuthenticatedUser(uid, email, perfil, restauranteId);

                    UsernamePasswordAuthenticationToken auth =
                            new UsernamePasswordAuthenticationToken(principal, null, authorities);
                    SecurityContextHolder.getContext().setAuthentication(auth);
                }
            }
        }

        filterChain.doFilter(request, response);
    }
}
