package com.articulolibre.articulolibre.service;

import com.articulolibre.articulolibre.dto.ClienteRequest;
import com.articulolibre.articulolibre.dto.ClienteResponse;
import com.articulolibre.articulolibre.entity.Cliente;
import com.articulolibre.articulolibre.repository.ClienteRepository;
import com.articulolibre.articulolibre.repository.PedidoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@Validated
@Transactional(readOnly = true)
public class ClienteService {

    private final ClienteRepository clienteRepository;
    private final PedidoRepository pedidoRepository;

    public ClienteService(ClienteRepository clienteRepository, PedidoRepository pedidoRepository) {
        this.clienteRepository = clienteRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<ClienteResponse> listar() {
        return clienteRepository.findAll()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ClienteResponse buscarPorId(@NotNull @Positive Long id) {
        return clienteRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("No existe el cliente con ID " + id));
    }

    @Transactional
    public ClienteResponse crear(@NotNull @Valid ClienteRequest request) {
        String emailNormalizado = request.email().strip().toLowerCase();
        if (clienteRepository.existsByEmailIgnoreCase(emailNormalizado)) {
            throw new IllegalArgumentException("Ya existe un cliente registrado con el correo: " + emailNormalizado);
        }

        Cliente cliente = new Cliente(
                request.nombre().strip(),
                emailNormalizado,
                limpiarTexto(request.telefono()),
                limpiarTexto(request.direccion())
        );

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public ClienteResponse actualizar(@NotNull @Positive Long id, @NotNull @Valid ClienteRequest request) {
        Cliente cliente = clienteRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe el cliente con ID " + id));

        String emailNormalizado = request.email().strip().toLowerCase();
        clienteRepository.findByEmailIgnoreCase(emailNormalizado)
                .filter(existente -> !existente.getId().equals(id))
                .ifPresent(existente -> {
                    throw new IllegalArgumentException("Ya existe otro cliente con el correo: " + emailNormalizado);
                });

        cliente.actualizar(
                request.nombre().strip(),
                emailNormalizado,
                limpiarTexto(request.telefono()),
                limpiarTexto(request.direccion())
        );

        return toResponse(clienteRepository.save(cliente));
    }

    @Transactional
    public void eliminar(@NotNull @Positive Long id) {
        if (!clienteRepository.existsById(id)) {
            throw new NoSuchElementException("No existe el cliente con ID " + id);
        }
        if (pedidoRepository.existsByCliente_Id(id)) {
            throw new IllegalStateException("No se puede eliminar un cliente con pedidos asociados");
        }
        clienteRepository.deleteById(id);
    }

    private String limpiarTexto(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.strip();
    }

    private ClienteResponse toResponse(Cliente cliente) {
        return new ClienteResponse(
                cliente.getId(),
                cliente.getNombre(),
                cliente.getEmail(),
                cliente.getTelefono(),
                cliente.getDireccion()
        );
    }
}
