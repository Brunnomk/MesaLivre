package com.brunno.mesalivre.security;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ResponseStatusException;

@Component
public class TenantAccess {

    public AuthenticatedUser currentUser() {
        Authentication auth = SecurityContextHolder.getContext().getAuthentication();
        if (auth == null || !(auth.getPrincipal() instanceof AuthenticatedUser user)) {
            throw new ResponseStatusException(HttpStatus.UNAUTHORIZED, "Não autenticado.");
        }
        return user;
    }

    public boolean isPlatformAdmin() {
        return currentUser().isAdmin();
    }

    public Long requireRestaurantAccess(Long targetRestauranteId) {
        AuthenticatedUser user = currentUser();
        if (user.isAdmin()) {
            return targetRestauranteId;
        }
        if (user.restauranteId() == null) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Usuário sem restaurante vinculado.");
        }
        if (targetRestauranteId != null && !user.restauranteId().equals(targetRestauranteId)) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso negado a outro restaurante.");
        }
        return user.restauranteId();
    }

    public void requirePlatformAdmin() {
        if (!isPlatformAdmin()) {
            throw new ResponseStatusException(HttpStatus.FORBIDDEN, "Acesso restrito a administradores da plataforma.");
        }
    }
}
