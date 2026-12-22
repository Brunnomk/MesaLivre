package com.brunno.mesalivre.controller;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.http.ResponseEntity;
import org.springframework.http.MediaType;
import java.util.UUID;
import java.util.Map;
import java.nio.file.StandardCopyOption;
import java.nio.file.Path;
import java.nio.file.Files;
import java.io.IOException;

import com.brunno.mesalivre.model.MenuItem;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.repository.MenuItemRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import com.brunno.mesalivre.security.TenantAccess;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MenuItemController {

    private final MenuItemRepository menuItemRepository;
    private final RestauranteRepository restauranteRepository;
    private final TenantAccess tenantAccess;

    public record MenuItemRequest(
            String nome,
            String descricao,
            BigDecimal preco,
            String categoria,
            Boolean disponivelHoje,
            Integer ordem
    ) {}

    public record ToggleDisponibilidadeRequest(Boolean disponivelHoje) {}

    @GetMapping("/restaurantes/{restauranteId}/menu")
    public List<MenuItem> listar(@PathVariable Long restauranteId) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        return menuItemRepository.findByRestauranteIdOrderByOrdemAscIdAsc(scopedId);
    }

    @PostMapping("/restaurantes/{restauranteId}/menu")
    @ResponseStatus(HttpStatus.CREATED)
    public MenuItem criar(@PathVariable Long restauranteId, @RequestBody MenuItemRequest req) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        Restaurante restaurante = restauranteRepository.findById(scopedId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Restaurante não encontrado."));

        MenuItem item = MenuItem.builder()
                .restaurante(restaurante)
                .nome(req.nome())
                .descricao(req.descricao())
                .preco(req.preco())
                .categoria(req.categoria() != null ? req.categoria() : "PRATO_DO_DIA")
                .disponivelHoje(req.disponivelHoje() != null ? req.disponivelHoje() : true)
                .ordem(req.ordem() != null ? req.ordem() : 0)
                .build();

        return menuItemRepository.save(item);
    }

    @PutMapping("/menu/{id}")
    public MenuItem atualizar(@PathVariable Long id, @RequestBody MenuItemRequest req) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item do menu não encontrado."));
        tenantAccess.requireRestaurantAccess(item.getRestaurante().getId());

        if (req.nome() != null) item.setNome(req.nome());
        if (req.descricao() != null) item.setDescricao(req.descricao());
        if (req.preco() != null) item.setPreco(req.preco());
        if (req.categoria() != null) item.setCategoria(req.categoria());
        if (req.disponivelHoje() != null) item.setDisponivelHoje(req.disponivelHoje());
        if (req.ordem() != null) item.setOrdem(req.ordem());

        return menuItemRepository.save(item);
    }

    @PatchMapping("/menu/{id}/disponibilidade")
    public MenuItem alternarDisponibilidade(
            @PathVariable Long id,
            @RequestBody ToggleDisponibilidadeRequest req
    ) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item do menu não encontrado."));
        tenantAccess.requireRestaurantAccess(item.getRestaurante().getId());

        boolean novoValor = req != null && req.disponivelHoje() != null
                ? req.disponivelHoje()
                : !Boolean.TRUE.equals(item.getDisponivelHoje());
        item.setDisponivelHoje(novoValor);
        return menuItemRepository.save(item);
    }

    @DeleteMapping("/menu/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item do menu não encontrado."));
        tenantAccess.requireRestaurantAccess(item.getRestaurante().getId());
        menuItemRepository.delete(item);
    }

    @PostMapping(value = "/menu/{id}/imagem", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<?> uploadImagem(@PathVariable Long id, @RequestParam("file") MultipartFile file) {
        if (file == null || file.isEmpty()) {
            return ResponseEntity.badRequest().body(Map.of("error", "Arquivo de imagem obrigatório."));
        }

        String ext = switch (String.valueOf(file.getContentType())) {
            case "image/jpeg" -> ".jpg";
            case "image/png" -> ".png";
            case "image/webp" -> ".webp";
            default -> null;
        };
        if (ext == null) {
            return ResponseEntity.badRequest().body(Map.of("error", "Formato inválido. Use JPG, PNG ou WEBP."));
        }

        if (file.getSize() > 5L * 1024 * 1024) {
            return ResponseEntity.badRequest().body(Map.of("error", "Imagem excede o limite de 5 MB."));
        }

        MenuItem item = menuItemRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Item não encontrado"));

        try {
            Path uploadDir = Path.of("/opt/mesalivre/uploads/menu");
            Files.createDirectories(uploadDir);

            String filename = UUID.randomUUID() + ext;
            Path target = uploadDir.resolve(filename);
            Files.copy(file.getInputStream(), target, StandardCopyOption.REPLACE_EXISTING);

            item.setImagemUrl("/uploads/menu/" + filename);
            menuItemRepository.save(item);

            return ResponseEntity.ok(Map.of("imagemUrl", item.getImagemUrl()));
        } catch (IOException e) {
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                    .body(Map.of("error", "Falha ao salvar imagem."));
        }
    }
}
