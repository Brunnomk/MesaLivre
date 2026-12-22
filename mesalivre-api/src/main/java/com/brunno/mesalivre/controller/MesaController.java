package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.model.Mesa;
import com.brunno.mesalivre.security.AuthenticatedUser;
import com.brunno.mesalivre.security.TenantAccess;
import com.brunno.mesalivre.service.MesaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class MesaController {

    private final MesaService mesaService;
    private final TenantAccess tenantAccess;

    @GetMapping("/mesas")
    public List<Mesa> listarTodas() {
        AuthenticatedUser user = tenantAccess.currentUser();
        if (user.isAdmin()) {
            return mesaService.listarTodas();
        }
        Long restauranteId = tenantAccess.requireRestaurantAccess(null);
        return mesaService.listarPorRestaurante(restauranteId);
    }

    @GetMapping("/mesas/{id}")
    public Mesa buscarPorId(@PathVariable Long id) {
        Mesa mesa = mesaService.buscarPorId(id);
        Long restauranteId = mesa.getRestaurante() != null ? mesa.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return mesa;
    }

    @GetMapping("/restaurantes/{restauranteId}/mesas")
    public List<Mesa> listarPorRestaurante(@PathVariable Long restauranteId) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        return mesaService.listarPorRestaurante(scopedId);
    }

    @PostMapping("/restaurantes/{restauranteId}/mesas")
    @ResponseStatus(HttpStatus.CREATED)
    public Mesa criar(@PathVariable Long restauranteId, @RequestBody Mesa mesa) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        return mesaService.criar(scopedId, mesa);
    }

    @PutMapping("/mesas/{id}")
    public Mesa atualizar(@PathVariable Long id, @RequestBody Mesa mesa) {
        Mesa atual = mesaService.buscarPorId(id);
        Long restauranteId = atual.getRestaurante() != null ? atual.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return mesaService.atualizar(id, mesa);
    }

    @DeleteMapping("/mesas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        Mesa atual = mesaService.buscarPorId(id);
        Long restauranteId = atual.getRestaurante() != null ? atual.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        mesaService.excluir(id);
    }
}
