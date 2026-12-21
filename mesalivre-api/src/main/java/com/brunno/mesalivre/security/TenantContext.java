package com.brunno.mesalivre.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

@Component
public class TenantContext {

    public AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new IllegalStateException("Usuário autenticado não encontrado no contexto de segurança");
        }
        return user;
    }

    public Long requireRestauranteId() {
        AuthenticatedUser user = currentUser();
        if (user.restauranteId() == null) {
            throw new IllegalStateException("Usuário autenticado não possui restaurante vinculado");
        }
        return user.restauranteId();
    }
}
