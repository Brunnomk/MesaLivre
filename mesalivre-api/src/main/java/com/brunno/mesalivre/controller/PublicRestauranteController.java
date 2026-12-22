package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.model.MenuItem;
import com.brunno.mesalivre.model.Mesa;
import com.brunno.mesalivre.repository.MenuItemRepository;
import com.brunno.mesalivre.repository.MesaRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/public/r")
@RequiredArgsConstructor
public class PublicRestauranteController {

    private final RestauranteRepository restauranteRepository;
    private final MesaRepository mesaRepository;
    private final MenuItemRepository menuItemRepository;

    public record MesaPublicaDto(
            Long id,
            Integer numero,
            Integer capacidade,
            String localizacao,
            Boolean disponivel
    ) {}

    public record MenuItemPublicoDto(
            Long id,
            String nome,
            String descricao,
            BigDecimal preco,
            String categoria,
            Boolean disponivelHoje
    ,
            String imagemUrl) {}

    public record RestaurantePublicoDto(
            Long id,
            String nome,
            String slug,
            String endereco,
            String telefone,
            List<MesaPublicaDto> mesasDisponiveis,
            List<MenuItemPublicoDto> menuDoDia
    ) {}

    @GetMapping("/{slug}")
    public ResponseEntity<?> buscarPorSlug(@PathVariable String slug) {
        return restauranteRepository.findBySlug(slug.trim().toLowerCase())
                .<ResponseEntity<?>>map(r -> {
                    List<MesaPublicaDto> mesas = mesaRepository.findByRestauranteId(r.getId()).stream()
                            .filter(m -> Boolean.TRUE.equals(m.getDisponivel()))
                            .map(this::toMesaDto)
                            .toList();

                    List<MenuItemPublicoDto> menu = menuItemRepository
                            .findByRestauranteIdAndDisponivelHojeTrueOrderByOrdemAscIdAsc(r.getId()).stream()
                            .map(this::toMenuDto)
                            .toList();

                    RestaurantePublicoDto dto = new RestaurantePublicoDto(
                            r.getId(),
                            r.getNome(),
                            r.getSlug(),
                            r.getEndereco(),
                            r.getTelefone(),
                            mesas,
                            menu
                    );
                    return ResponseEntity.ok()
                            .cacheControl(CacheControl.noStore())
                            .body(dto);
                })
                .orElseGet(() -> ResponseEntity.status(404)
                        .body(Map.of("error", "Restaurante não encontrado")));
    }

    private MesaPublicaDto toMesaDto(Mesa mesa) {
        return new MesaPublicaDto(
                mesa.getId(),
                mesa.getNumero(),
                mesa.getCapacidade(),
                mesa.getLocalizacao(),
                mesa.getDisponivel()
        );
    }

    private MenuItemPublicoDto toMenuDto(MenuItem item) {
        return new MenuItemPublicoDto(
                item.getId(),
                item.getNome(),
                item.getDescricao(),
                item.getPreco(),
                item.getCategoria(),
                item.getDisponivelHoje(),
                item.getImagemUrl()
        );
    }
}
