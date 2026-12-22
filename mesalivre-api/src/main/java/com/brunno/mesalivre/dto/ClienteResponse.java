package com.brunno.mesalivre.dto;

import com.brunno.mesalivre.model.Cliente;

public record ClienteResponse(
        Long id,
        Long restauranteId,
        String nome,
        String telefone,
        String email
) {
    public static ClienteResponse from(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getRestaurante() != null ? cliente.getRestaurante().getId() : null,
                cliente.getNome(),
                cliente.getTelefone(),
                cliente.getEmail()
        );
    }
}
