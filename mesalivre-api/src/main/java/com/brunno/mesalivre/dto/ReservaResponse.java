package com.brunno.mesalivre.dto;

import com.brunno.mesalivre.enums.StatusReserva;
import com.brunno.mesalivre.model.Reserva;

import java.time.LocalDate;
import java.time.LocalTime;

public record ReservaResponse(
        Long id,
        Long restauranteId,
        Long mesaId,
        Integer mesaNumero,
        Long clienteId,
        String clienteNome,
        LocalDate data,
        LocalTime horaInicio,
        LocalTime horaFim,
        Integer quantidadePessoas,
        String observacao,
        StatusReserva status
) {
    public static ReservaResponse from(Reserva r) {
        return new ReservaResponse(
                r.getId(),
                r.getRestaurante() != null ? r.getRestaurante().getId() : null,
                r.getMesa() != null ? r.getMesa().getId() : null,
                r.getMesa() != null ? r.getMesa().getNumero() : null,
                r.getCliente() != null ? r.getCliente().getId() : null,
                r.getCliente() != null ? r.getCliente().getNome() : null,
                r.getData(),
                r.getHoraInicio(),
                r.getHoraFim(),
                r.getQuantidadePessoas(),
                r.getObservacao(),
                r.getStatus()
        );
    }
}
