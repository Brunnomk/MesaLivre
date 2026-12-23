package com.brunno.mesalivre.dto;

import com.brunno.mesalivre.model.MenuDia;

import java.math.BigDecimal;
import java.time.LocalDate;

public record MenuDiaResponse(
        Long id,
        Long restauranteId,
        LocalDate data,
        String nomePrato,
        String descricao,
        BigDecimal preco,
        String alergenos,
        Boolean esgotado,
        Boolean ativo
) {
    public static MenuDiaResponse fromEntity(MenuDia m) {
        return new MenuDiaResponse(
                m.getId(),
                m.getRestaurante().getId(),
                m.getData(),
                m.getNomePrato(),
                m.getDescricao(),
                m.getPreco(),
                m.getAlergenos(),
                m.getEsgotado(),
                m.getAtivo()
        );
    }
}
