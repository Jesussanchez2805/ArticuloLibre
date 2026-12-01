package com.articulolibre.articulolibre.dto;

import java.math.BigDecimal;

public record ArticuloResponse(
        Long id,
        String nombre,
        String descripcion,
        BigDecimal precio,
        Integer stock,
        boolean envioGratis,
        String imagenUrl
) {
}
