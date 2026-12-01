package com.articulolibre.articulolibre.dto;

import com.articulolibre.articulolibre.entity.Pedido;
import jakarta.validation.constraints.NotNull;

public record PedidoEstadoRequest(
        @NotNull(message = "El estado es obligatorio")
        Pedido.Estado estado
) {
}
