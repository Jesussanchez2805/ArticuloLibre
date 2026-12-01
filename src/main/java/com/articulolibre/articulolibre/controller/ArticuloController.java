package com.articulolibre.articulolibre.controller;

import com.articulolibre.articulolibre.dto.ArticuloRequest;
import com.articulolibre.articulolibre.dto.ArticuloResponse;
import com.articulolibre.articulolibre.service.ArticuloService;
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
@RequestMapping("/api/articulos")
@Tag(name = "Artículos", description = "Gestión de artículos del catálogo")
public class ArticuloController {

    private final ArticuloService articuloService;

    public ArticuloController(ArticuloService articuloService) {
        this.articuloService = articuloService;
    }

    @GetMapping
    @Operation(summary = "Listar artículos o buscar por nombre")
    public ResponseEntity<List<ArticuloResponse>> listar(@RequestParam(required = false) String buscar) {
        return ResponseEntity.ok(articuloService.listar(buscar));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar artículo por ID")
    public ResponseEntity<ArticuloResponse> buscarPorId(@PathVariable @Positive Long id) {
        return ResponseEntity.ok(articuloService.buscarPorId(id));
    }

    @PostMapping
    @Operation(summary = "Crear artículo")
    public ResponseEntity<ArticuloResponse> crear(@Valid @RequestBody ArticuloRequest request) {
        ArticuloResponse creado = articuloService.crear(request);
        URI ubicacion = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(creado.id())
                .toUri();
        return ResponseEntity.created(ubicacion).body(creado);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Actualizar artículo")
    public ResponseEntity<ArticuloResponse> actualizar(
            @PathVariable @Positive Long id,
            @Valid @RequestBody ArticuloRequest request
    ) {
        return ResponseEntity.ok(articuloService.actualizar(id, request));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Eliminar artículo")
    public ResponseEntity<Void> eliminar(@PathVariable @Positive Long id) {
        articuloService.eliminar(id);
        return ResponseEntity.noContent().build();
    }
}
