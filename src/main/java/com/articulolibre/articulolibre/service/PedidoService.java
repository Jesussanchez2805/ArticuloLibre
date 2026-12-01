package com.articulolibre.articulolibre.service;

import com.articulolibre.articulolibre.dto.PedidoRequest;
import com.articulolibre.articulolibre.dto.PedidoResponse;
import com.articulolibre.articulolibre.entity.Articulo;
import com.articulolibre.articulolibre.entity.Cliente;
import com.articulolibre.articulolibre.entity.Pedido;
import com.articulolibre.articulolibre.repository.ArticuloRepository;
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
public class PedidoService {

    private final PedidoRepository pedidoRepository;
    private final ClienteRepository clienteRepository;
    private final ArticuloRepository articuloRepository;

    public PedidoService(
            PedidoRepository pedidoRepository,
            ClienteRepository clienteRepository,
            ArticuloRepository articuloRepository
    ) {
        this.pedidoRepository = pedidoRepository;
        this.clienteRepository = clienteRepository;
        this.articuloRepository = articuloRepository;
    }

    public List<PedidoResponse> listar(Long clienteId) {
        List<Pedido> pedidos = (clienteId != null)
                ? pedidoRepository.findByCliente_Id(clienteId)
                : pedidoRepository.findAll();

        return pedidos.stream()
                .map(this::toResponse)
                .toList();
    }

    public PedidoResponse buscarPorId(@NotNull @Positive Long id) {
        return pedidoRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("No existe el pedido con ID " + id));
    }

    @Transactional
    public PedidoResponse crear(@NotNull @Valid PedidoRequest request) {
        Cliente cliente = clienteRepository.findById(request.clienteId())
                .orElseThrow(() -> new NoSuchElementException("No existe el cliente con ID " + request.clienteId()));

        Articulo articulo = articuloRepository.findById(request.articuloId())
                .orElseThrow(() -> new NoSuchElementException("No existe el artículo con ID " + request.articuloId()));

        articulo.descontarStock(request.cantidad());
        Pedido pedido = new Pedido(cliente, articulo, request.cantidad());

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public PedidoResponse actualizarEstado(@NotNull @Positive Long id, @NotNull Pedido.Estado nuevoEstado) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe el pedido con ID " + id));

        Pedido.Estado estadoAnterior = pedido.getEstado();
        pedido.cambiarEstado(nuevoEstado);

        if (estadoAnterior != Pedido.Estado.CANCELADO && nuevoEstado == Pedido.Estado.CANCELADO) {
            pedido.getArticulo().reponerStock(pedido.getCantidad());
        }

        return toResponse(pedidoRepository.save(pedido));
    }

    @Transactional
    public void eliminar(@NotNull @Positive Long id) {
        Pedido pedido = pedidoRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe el pedido con ID " + id));

        if (pedido.getEstado() != Pedido.Estado.CANCELADO) {
            pedido.getArticulo().reponerStock(pedido.getCantidad());
        }

        pedidoRepository.delete(pedido);
    }

    private PedidoResponse toResponse(Pedido pedido) {
        return new PedidoResponse(
                pedido.getId(),
                pedido.getCliente().getId(),
                pedido.getCliente().getNombre(),
                pedido.getArticulo().getId(),
                pedido.getArticulo().getNombre(),
                pedido.getCantidad(),
                pedido.getPrecioUnitario(),
                pedido.getTotal(),
                pedido.getEstado(),
                pedido.getFechaCreacion()
        );
    }
}
