package com.articulolibre.articulolibre.repository;

import com.articulolibre.articulolibre.entity.Articulo;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ArticuloRepository extends JpaRepository<Articulo, Long> {
    List<Articulo> findByNombreContainingIgnoreCase(String nombre);
}
