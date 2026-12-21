package com.brunno.mesalivre.service;

import com.brunno.mesalivre.model.Cliente;
import com.brunno.mesalivre.model.Restaurante;
import com.brunno.mesalivre.repository.ClienteRepository;
import com.brunno.mesalivre.repository.ReservaRepository;
import com.brunno.mesalivre.repository.RestauranteRepository;
import com.brunno.mesalivre.security.TenantContext;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final RestauranteRepository restauranteRepository;
    private final ReservaRepository reservaRepository;
    private final TenantContext tenantContext;

    public List<Cliente> listarTodos() {
        return clienteRepository.findByRestauranteId(tenantContext.requireRestauranteId());
    }

    public Cliente buscarPorId(Long id) {
        Long restauranteId = tenantContext.requireRestauranteId();
        return clienteRepository.findByIdAndRestauranteId(id, restauranteId)
                .orElseThrow(() -> new RuntimeException("Cliente não encontrado"));
    }

    public Cliente criar(Cliente cliente) {
        Long restauranteId = tenantContext.requireRestauranteId();
        Restaurante restaurante = restauranteRepository.findById(restauranteId)
                .orElseThrow(() -> new RuntimeException("Restaurante não encontrado"));

        cliente.setRestaurante(restaurante);
        return clienteRepository.save(cliente);
    }

    public Cliente atualizar(Long id, Cliente clienteAtualizado) {
        Cliente cliente = buscarPorId(id);

        cliente.setNome(clienteAtualizado.getNome());
        cliente.setTelefone(clienteAtualizado.getTelefone());
        cliente.setEmail(clienteAtualizado.getEmail());

        return clienteRepository.save(cliente);
    }

    public void excluir(Long id) {
        Cliente cliente = buscarPorId(id);

        if (reservaRepository.existsByClienteId(id)) {
            throw new RuntimeException("Não é possível excluir este cliente porque existem reservas associadas.");
        }

        clienteRepository.delete(cliente);
    }
}
