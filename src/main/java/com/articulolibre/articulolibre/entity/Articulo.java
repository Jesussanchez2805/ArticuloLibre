package com.articulolibre.articulolibre.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Entity
@Table(name = "articulos")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class Articulo {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 150)
    private String nombre;

    @Column(length = 500)
    private String descripcion;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal precio;

    @Column(nullable = false)
    private Integer stock;

    @Column(name = "envio_gratis", nullable = false)
    private boolean envioGratis;

    @Column(name = "imagen_url", length = 500)
    private String imagenUrl;

    public Articulo(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            boolean envioGratis,
            String imagenUrl
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.envioGratis = envioGratis;
        this.imagenUrl = imagenUrl;
    }

    public void actualizar(
            String nombre,
            String descripcion,
            BigDecimal precio,
            Integer stock,
            boolean envioGratis,
            String imagenUrl
    ) {
        this.nombre = nombre;
        this.descripcion = descripcion;
        this.precio = precio;
        this.stock = stock;
        this.envioGratis = envioGratis;
        this.imagenUrl = imagenUrl;
    }

    public void descontarStock(int cantidad) {
        if (cantidad <= 0) {
            throw new IllegalArgumentException("La cantidad debe ser mayor a cero");
        }
        if (this.stock < cantidad) {
            throw new IllegalArgumentException(
                    "Stock insuficiente para el artículo '" + this.nombre + "'. Disponible: " + this.stock
            );
        }
        this.stock -= cantidad;
    }

    public void reponerStock(int cantidad) {
        if (cantidad > 0) {
            this.stock += cantidad;
        }
    }
}
