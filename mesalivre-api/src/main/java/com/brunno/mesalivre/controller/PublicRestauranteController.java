package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.dto.MenuDiaResponse;
import com.brunno.mesalivre.dto.RestaurantePublicoResponse;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.repository.MenuDiaRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/public/restaurantes")
@RequiredArgsConstructor
public class PublicRestauranteController {

    private final RestauranteRepository restauranteRepository;
    private final MenuDiaRepository menuDiaRepository;

    @GetMapping("/{id}")
    public RestaurantePublicoResponse buscarPublico(
            @PathVariable Long id,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        Restaurante r = restauranteRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado"));

        LocalDate dataConsulta = data != null ? data : LocalDate.now();
        List<MenuDiaResponse> menu = menuDiaRepository
                .findByRestauranteIdAndDataOrderByIdAsc(r.getId(), dataConsulta)
                .stream()
                .filter(m -> Boolean.TRUE.equals(m.getAtivo()))
                .map(MenuDiaResponse::fromEntity)
                .toList();

        return new RestaurantePublicoResponse(
                r.getId(),
                r.getNome(),
                r.getEndereco(),
                r.getTelefone(),
                menu
        );
    }
}
