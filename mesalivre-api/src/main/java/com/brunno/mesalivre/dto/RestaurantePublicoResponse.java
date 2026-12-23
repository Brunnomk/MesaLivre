package com.brunno.mesalivre.dto;

import java.util.List;

public record RestaurantePublicoResponse(
        Long id,
        String nome,
        String endereco,
        String telefone,
        List<MenuDiaResponse> menuDoDia
) {}
