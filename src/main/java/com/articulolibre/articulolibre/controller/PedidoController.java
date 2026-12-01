package com.articulolibre.articulolibre.controller;

import com.articulolibre.articulolibre.dto.PedidoEstadoRequest;
import com.articulolibre.articulolibre.dto.PedidoRequest;
import com.articulolibre.articulolibre.dto.PedidoResponse;
import com.articulolibre.articulolibre.service.PedidoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/pedidos")
@Tag(name = "Pedidos", description = "Creación y seguimiento de pedidos")
public class PedidoController {

    private final PedidoService pedidoService;

    public PedidoController(PedidoService pedidoService) {
        this.pedidoService = pedidoService;
    }

    @GetMapping
    @Operation(summary = "Listar pedidos o filtrar por cliente")
    public ResponseEntity<List<PedidoResponse>> listar(@RequestParam(required = false) @Positive Long clienteId) {
        return ResponseEntity.ok(pedidoService.listar(clienteId));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pedido por ID")
    public ResponseEntity<PedidoResponse> buscarPorId(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(pedidoService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear pedido")
    public ResponseEntity<PedidoResponse> crear(@Valid @RequestBody PedidoRequest request) {
        PedidoResponse creado = pedidoService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PatchMapping("/{id}/estado")
    @Operation(summary = "Actualizar estado del pedido")
    public ResponseEntity<PedidoResponse> actualizarEstado(
            @PathVariable @Positive Long id,
            @Valid @RequestBody PedidoEstadoRequest request
    ) {
        return ResponseEntity.ok(pedidoService.actualizarEstado(id, request.estado()));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar pedido")
    public ResponseEntity<Void> eliminar(@PathVariable @Positive Long id) {
        pedidoService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
