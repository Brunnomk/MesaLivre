package com.brunno.mesalivre.controller;

import com.brunno.mesalivre.dto.ReservaResponse;
import com.brunno.mesalivre.model.Reserva;
import com.brunno.mesalivre.security.AuthenticatedUser;
import com.brunno.mesalivre.security.TenantAccess;
import com.brunno.mesalivre.service.ReservaService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class ReservaController {

    private final ReservaService reservaService;
    private final TenantAccess tenantAccess;

    @GetMapping("/reservas")
    public List<ReservaResponse> listarTodas() {
        AuthenticatedUser user = tenantAccess.currentUser();
        List<Reserva> reservas = user.isAdmin()
                ? reservaService.listarTodas()
                : reservaService.listarPorRestaurante(tenantAccess.requireRestaurantAccess(null));
        return reservas.stream().map(ReservaResponse::from).toList();
    }

    @GetMapping("/reservas/{id}")
    public ReservaResponse buscarPorId(@PathVariable Long id) {
        Reserva reserva = reservaService.buscarPorId(id);
        Long restauranteId = reserva.getRestaurante() != null ? reserva.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return ReservaResponse.from(reserva);
    }

    @GetMapping("/restaurantes/{restauranteId}/reservas")
    public List<ReservaResponse> listarPorRestaurante(@PathVariable Long restauranteId) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        return reservaService.listarPorRestaurante(scopedId).stream()
                .map(ReservaResponse::from)
                .toList();
    }

    @GetMapping("/mesas/{mesaId}/reservas")
    public List<ReservaResponse> listarPorMesa(@PathVariable Long mesaId) {
        List<Reserva> reservas = reservaService.listarPorMesa(mesaId);
        if (!reservas.isEmpty()) {
            Long restauranteId = reservas.get(0).getRestaurante() != null ? reservas.get(0).getRestaurante().getId() : null;
            tenantAccess.requireRestaurantAccess(restauranteId);
        } else {
            tenantAccess.requireRestaurantAccess(null);
        }
        return reservas.stream().map(ReservaResponse::from).toList();
    }

    @GetMapping("/clientes/{clienteId}/reservas")
    public List<ReservaResponse> listarPorCliente(@PathVariable Long clienteId) {
        AuthenticatedUser user = tenantAccess.currentUser();
        List<Reserva> reservas = reservaService.listarPorCliente(clienteId);
        if (user.isAdmin()) {
            return reservas.stream().map(ReservaResponse::from).toList();
        }
        Long scopedId = tenantAccess.requireRestaurantAccess(null);
        return reservas.stream()
                .filter(r -> r.getRestaurante() != null && scopedId.equals(r.getRestaurante().getId()))
                .map(ReservaResponse::from)
                .toList();
    }

    @GetMapping("/reservas/data/{data}")
    public List<ReservaResponse> listarPorData(
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate data
    ) {
        AuthenticatedUser user = tenantAccess.currentUser();
        List<Reserva> reservas = reservaService.listarPorData(data);
        if (user.isAdmin()) {
            return reservas.stream().map(ReservaResponse::from).toList();
        }
        Long scopedId = tenantAccess.requireRestaurantAccess(null);
        return reservas.stream()
                .filter(r -> r.getRestaurante() != null && scopedId.equals(r.getRestaurante().getId()))
                .map(ReservaResponse::from)
                .toList();
    }

    @PostMapping("/restaurantes/{restauranteId}/mesas/{mesaId}/clientes/{clienteId}/reservas")
    @ResponseStatus(HttpStatus.CREATED)
    public ReservaResponse criar(
            @PathVariable Long restauranteId,
            @PathVariable Long mesaId,
            @PathVariable Long clienteId,
            @RequestBody Reserva reserva
    ) {
        Long scopedId = tenantAccess.requireRestaurantAccess(restauranteId);
        return ReservaResponse.from(reservaService.criar(scopedId, mesaId, clienteId, reserva));
    }

    @PatchMapping("/reservas/{id}/confirmar")
    public ReservaResponse confirmar(@PathVariable Long id) {
        Reserva reserva = reservaService.buscarPorId(id);
        Long restauranteId = reserva.getRestaurante() != null ? reserva.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return ReservaResponse.from(reservaService.confirmar(id));
    }

    @PatchMapping("/reservas/{id}/cancelar")
    public ReservaResponse cancelar(@PathVariable Long id) {
        Reserva reserva = reservaService.buscarPorId(id);
        Long restauranteId = reserva.getRestaurante() != null ? reserva.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return ReservaResponse.from(reservaService.cancelar(id));
    }

    @PatchMapping("/reservas/{id}/finalizar")
    public ReservaResponse finalizar(@PathVariable Long id) {
        Reserva reserva = reservaService.buscarPorId(id);
        Long restauranteId = reserva.getRestaurante() != null ? reserva.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        return ReservaResponse.from(reservaService.finalizar(id));
    }

    @DeleteMapping("/reservas/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void excluir(@PathVariable Long id) {
        Reserva reserva = reservaService.buscarPorId(id);
        Long restauranteId = reserva.getRestaurante() != null ? reserva.getRestaurante().getId() : null;
        tenantAccess.requireRestaurantAccess(restauranteId);
        reservaService.excluir(id);
    }
}
