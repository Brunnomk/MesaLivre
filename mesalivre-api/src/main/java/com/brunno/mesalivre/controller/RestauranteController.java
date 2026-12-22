package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.security.AuthenticatedUser;
import com.brunno.mesalivre.security.TenantAccess;
import com.brunno.mesalivre.service.RestauranteService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/restaurantes")
@RequiredArgsConstructor
public class RestauranteController {

    private final RestauranteService restauranteService;
    private final TenantAccess tenantAccess;

    @GetMapping
    public List<Restaurante> listarTodos() {
        AuthenticatedUser user = tenantAccess.currentUser();
        if (user.isAdmin()) {
            return restauranteService.listarTodos();
        }
        Long restauranteId = tenantAccess.requireRestaurantAccess(null);
        return List.of(restauranteService.buscarPorId(restauranteId));
    }

    @GetMapping("/{id}")
    public Restaurante buscarPorId(@PathVariable Long id) {
        tenantAccess.requireRestaurantAccess(id);
        return restauranteService.buscarPorId(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Restaurante criar(@RequestBody Restaurante restaurante) {
        tenantAccess.requirePlatformAdmin();
        return restauranteService.criar(restaurante);
    }

    @PutMapping("/{id}")
    public Restaurante atualizar(@PathVariable Long id, @RequestBody Restaurante restaurante) {
        tenantAccess.requireRestaurantAccess(id);
        return restauranteService.atualizar(id, restaurante);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        tenantAccess.requirePlatformAdmin();
        restauranteService.excluir(id);
    }
}
