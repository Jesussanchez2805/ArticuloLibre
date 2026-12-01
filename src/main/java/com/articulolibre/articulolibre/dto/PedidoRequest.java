package com.articulolibre.articulolibre.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record PedidoRequest(
        @NotNull(message = "El cliente es obligatorio")
        @Positive(message = "El ID de cliente debe ser positivo")
        Long clienteId,

        @NotNull(message = "El artículo es obligatorio")
        @Positive(message = "El ID de artículo debe ser positivo")
        Long articuloId,

        @NotNull(message = "La cantidad es obligatoria")
        @Positive(message = "La cantidad debe ser mayor a cero")
        Integer cantidad
) {
}
