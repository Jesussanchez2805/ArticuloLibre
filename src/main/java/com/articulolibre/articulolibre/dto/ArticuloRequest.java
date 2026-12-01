package com.articulolibre.articulolibre.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ArticuloRequest(
        @NotBlank(message = "El nombre es obligatorio")
        @Size(max = 150, message = "El nombre no puede superar 150 caracteres")
        String nombre,

        @Size(max = 500, message = "La descripción no puede superar 500 caracteres")
        String descripcion,

        @NotNull(message = "El precio es obligatorio")
        @DecimalMin(value = "0.01", message = "El precio debe ser mayor a 0")
        @Digits(integer = 17, fraction = 2, message = "El precio admite hasta 2 decimales")
        BigDecimal precio,

        @NotNull(message = "El stock es obligatorio")
        @Min(value = 0, message = "El stock no puede ser negativo")
        Integer stock,

        boolean envioGratis,

        @Size(max = 500, message = "La URL de imagen no puede superar 500 caracteres")
        String imagenUrl
) {
}
