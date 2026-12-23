package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.dto.MenuDiaResponse;
import com.brunno.mesalivre.service.MenuDiaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/menu-dia")
@RequiredArgsConstructor
public class MenuDiaController {

    private final MenuDiaService menuDiaService;

    public record CriarMenuDiaRequest(
            Long restauranteId,
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data,
            String nomePrato,
            String descricao,
            BigDecimal preco,
            String alergenos
    ) {}

    public record EsgotadoRequest(boolean esgotado) {}

    @GetMapping
    public List<MenuDiaResponse> listar(
            @RequestParam Long restauranteId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        return menuDiaService.listar(restauranteId, data);
    }

    @PostMapping
    public MenuDiaResponse criar(@RequestBody CriarMenuDiaRequest req) {
        LocalDate data = req.data() != null ? req.data() : LocalDate.now();
        return menuDiaService.criar(
                req.restauranteId(),
                data,
                req.nomePrato(),
                req.descricao(),
                req.preco(),
                req.alergenos()
        );
    }

    @PatchMapping("/{id}/esgotado")
    public MenuDiaResponse atualizarEsgotado(
            @RequestParam Long restauranteId,
            @PathVariable Long id,
            @RequestBody EsgotadoRequest req
    ) {
        return menuDiaService.atualizarEsgotado(restauranteId, id, req.esgotado());
    }

    @PostMapping("/duplicar-ontem")
    public List<MenuDiaResponse> duplicarDeOntem(
            @RequestParam Long restauranteId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        LocalDate destino = data != null ? data : LocalDate.now();
        return menuDiaService.duplicarDeOntem(restauranteId, destino);
    }
}
