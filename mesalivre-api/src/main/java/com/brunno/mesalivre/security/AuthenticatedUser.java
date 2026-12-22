package com.brunno.mesalivre.security;

public record AuthenticatedUser(
        Long id,
        String email,
        String perfil,
        Long restauranteId
) {
    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(perfil) || "SUPER_ADMIN".equalsIgnoreCase(perfil);
    }

    public boolean isSuperAdmin() {
        return "SUPER_ADMIN".equalsIgnoreCase(perfil);
    }
}
