package com.articulolibre.articulolibre.repository;

import com.articulolibre.articulolibre.entity.Pedido;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface PedidoRepository extends JpaRepository<Pedido, Long> {

    @Override
    @EntityGraph(attributePaths = {"cliente", "articulo"})
    List<Pedido> findAll();

    @Override
    @EntityGraph(attributePaths = {"cliente", "articulo"})
    Optional<Pedido> findById(Long id);

    @EntityGraph(attributePaths = {"cliente", "articulo"})
    List<Pedido> findByCliente_Id(Long clienteId);

    boolean existsByCliente_Id(Long clienteId);

    boolean existsByArticulo_Id(Long articuloId);
}
