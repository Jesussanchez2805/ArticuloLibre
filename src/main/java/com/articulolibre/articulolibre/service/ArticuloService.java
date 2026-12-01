package com.articulolibre.articulolibre.service;

import com.articulolibre.articulolibre.dto.ArticuloRequest;
import com.articulolibre.articulolibre.dto.ArticuloResponse;
import com.articulolibre.articulolibre.entity.Articulo;
import com.articulolibre.articulolibre.repository.ArticuloRepository;
import com.articulolibre.articulolibre.repository.PedidoRepository;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.validation.annotation.Validated;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@Validated
@Transactional(readOnly = true)
public class ArticuloService {

    private final ArticuloRepository articuloRepository;
    private final PedidoRepository pedidoRepository;

    public ArticuloService(ArticuloRepository articuloRepository, PedidoRepository pedidoRepository) {
        this.articuloRepository = articuloRepository;
        this.pedidoRepository = pedidoRepository;
    }

    public List<ArticuloResponse> listar(String buscar) {
        List<Articulo> articulos = (buscar != null && !buscar.isBlank())
                ? articuloRepository.findByNombreContainingIgnoreCase(buscar.strip())
                : articuloRepository.findAll();

        return articulos.stream()
                .map(this::toResponse)
                .toList();
    }

    public ArticuloResponse buscarPorId(@NotNull @Positive Long id) {
        return articuloRepository.findById(id)
                .map(this::toResponse)
                .orElseThrow(() -> new NoSuchElementException("No existe el artículo con ID " + id));
    }

    @Transactional
    public ArticuloResponse crear(@NotNull @Valid ArticuloRequest request) {
        BigDecimal precio = request.precio().setScale(2, RoundingMode.HALF_UP);
        Articulo articulo = new Articulo(
                request.nombre().strip(),
                limpiarTexto(request.descripcion()),
                precio,
                request.stock(),
                request.envioGratis(),
                limpiarTexto(request.imagenUrl())
        );

        return toResponse(articuloRepository.save(articulo));
    }

    @Transactional
    public ArticuloResponse actualizar(@NotNull @Positive Long id, @NotNull @Valid ArticuloRequest request) {
        Articulo articulo = articuloRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("No existe el artículo con ID " + id));

        BigDecimal precio = request.precio().setScale(2, RoundingMode.HALF_UP);
        articulo.actualizar(
                request.nombre().strip(),
                limpiarTexto(request.descripcion()),
                precio,
                request.stock(),
                request.envioGratis(),
                limpiarTexto(request.imagenUrl())
        );

        return toResponse(articuloRepository.save(articulo));
    }

    @Transactional
    public void eliminar(@NotNull @Positive Long id) {
        if (!articuloRepository.existsById(id)) {
            throw new NoSuchElementException("No existe el artículo con ID " + id);
        }
        if (pedidoRepository.existsByArticulo_Id(id)) {
            throw new IllegalStateException("No se puede eliminar un artículo con pedidos asociados");
        }
        articuloRepository.deleteById(id);
    }

    private String limpiarTexto(String valor) {
        return (valor == null || valor.isBlank()) ? null : valor.strip();
    }

    private ArticuloResponse toResponse(Articulo articulo) {
        return new ArticuloResponse(
                articulo.getId(),
                articulo.getNombre(),
                articulo.getDescripcion(),
                articulo.getPrecio(),
                articulo.getStock(),
                articulo.isEnvioGratis(),
                articulo.getImagenUrl()
        );
    }
}
