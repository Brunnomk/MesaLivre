package com.brunno.mesalivre.service;

import com.brunno.mesalivre.model.Mesa;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.repository.MesaRepository;
import com.brunno.mesalivre.repository.ReservaRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import com.brunno.mesalivre.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class MesaService {

    private final MesaRepository mesaRepository;
    private final RestauranteRepository restauranteRepository;
    private final ReservaRepository reservaRepository;
    private final TenantContext tenantContext;

    private Long resolverTenantId(Long informado) {
        Long tenantToken = tenantContext.requireRestauranteId();
        if (informado != null && !informado.equals(tenantToken)) {
            throw new SecurityException("Acesso negado para outro restaurante");
        }
        return tenantToken;
    }

    public List<Mesa> listarTodas() {
        return mesaRepository.findByRestauranteId(tenantContext.requireRestauranteId());
    }

    public Mesa buscarPorId(Long id) {
        Long restauranteId = tenantContext.requireRestauranteId();
        return mesaRepository.findByIdAndRestauranteId(id, restauranteId)
                .orElseThrow(() -> new RuntimeException("Mesa não encontrada"));
    }

    public List<Mesa> listarPorRestaurante(Long restauranteId) {
        return mesaRepository.findByRestauranteId(resolverTenantId(restauranteId));
    }

    public Mesa criar(Long restauranteId, Mesa mesa) {
        Long tenantId = resolverTenantId(restauranteId);
        Restaurante restaurante = restauranteRepository.findById(tenantId)
                .orElseThrow(() -> new RuntimeException("Restaurante não encontrado"));

        mesa.setRestaurante(restaurante);
        return mesaRepository.save(mesa);
    }

    public Mesa atualizar(Long id, Mesa mesaAtualizada) {
        Mesa mesa = buscarPorId(id);

        mesa.setNumero(mesaAtualizada.getNumero());
        mesa.setCapacidade(mesaAtualizada.getCapacidade());
        mesa.setLocalizacao(mesaAtualizada.getLocalizacao());
        mesa.setDisponivel(mesaAtualizada.getDisponivel());

        return mesaRepository.save(mesa);
    }

    public void excluir(Long id) {
        Mesa mesa = buscarPorId(id);

        if (reservaRepository.existsByMesaId(id)) {
            throw new RuntimeException("Não é possível excluir esta mesa porque existem reservas associadas.");
        }

        mesaRepository.delete(mesa);
    }
}
