package com.brunno.mesalivre.service;

import com.brunno.mesalivre.dto.MenuDiaResponse;
import com.brunno.mesalivre.model.MenuDia;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.repository.MenuDiaRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class MenuDiaService {

    private final MenuDiaRepository menuDiaRepository;
    private final RestauranteRepository restauranteRepository;

    public List<MenuDiaResponse> listar(Long restauranteId, LocalDate data) {
        return menuDiaRepository.findByRestauranteIdAndDataOrderByIdAsc(restauranteId, data)
                .stream()
                .map(MenuDiaResponse::fromEntity)
                .toList();
    }

    @Transactional
    public MenuDiaResponse criar(
            Long restauranteId,
            LocalDate data,
            String nomePrato,
            String descricao,
            BigDecimal preco,
            String alergenos
    ) {
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new IllegalArgumentException("Restaurante não encontrado"));

        MenuDia item = MenuDia.builder()
                .restaurante(restaurante)
                .data(data)
                .nomePrato(nomePrato)
                .descricao(descricao)
                .preco(preco)
                .alergenos(alergenos)
                .esgotado(false)
                .ativo(true)
                .build();

        return MenuDiaResponse.fromEntity(menuDiaRepository.save(item));
    }

    @Transactional
    public MenuDiaResponse atualizarEsgotado(Long restauranteId, Long id, boolean esgotado) {
        MenuDia item = menuDiaRepository.findByIdAndRestauranteId(id, restauranteId)
                .orElseThrow(() -> new IllegalArgumentException("Item do menu não encontrado"));
        item.setEsgotado(esgotado);
        return MenuDiaResponse.fromEntity(menuDiaRepository.save(item));
    }

    @Transactional
    public List<MenuDiaResponse> duplicarDeOntem(Long restauranteId, LocalDate dataDestino) {
        LocalDate ontem = dataDestino.minusDays(1);
        List<MenuDia> itensOntem = menuDiaRepository.findByRestauranteIdAndDataOrderByIdAsc(restauranteId, ontem);
        if (itensOntem.isEmpty()) {
            return List.of();
        }

        List<MenuDia> copias = itensOntem.stream()
                .filter(MenuDia::getAtivo)
                .map(src -> MenuDia.builder()
                        .restaurante(src.getRestaurante())
                        .data(dataDestino)
                        .nomePrato(src.getNomePrato())
                        .descricao(src.getDescricao())
                        .preco(src.getPreco())
                        .alergenos(src.getAlergenos())
                        .esgotado(false)
                        .ativo(true)
                        .build())
                .toList();

        return menuDiaRepository.saveAll(copias).stream()
                .map(MenuDiaResponse::fromEntity)
                .toList();
    }
}
