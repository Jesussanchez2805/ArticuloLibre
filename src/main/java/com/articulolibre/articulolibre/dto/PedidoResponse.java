package com.articulolibre.articulolibre.dto;

import com.articulolibre.articulolibre.entity.Pedido;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoResponse(
        Long id,
        Long clienteId,
        String clienteNombre,
        Long articuloId,
        String articuloNombre,
        Integer cantidad,
        BigDecimal precioUnitario,
        BigDecimal total,
        Pedido.Estado estado,
        LocalDateTime fechaCreacion
) {
}
