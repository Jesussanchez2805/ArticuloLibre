package com.articulolibre.articulolibre.config;

import com.articulolibre.articulolibre.entity.Articulo;
import com.articulolibre.articulolibre.entity.Cliente;
import com.articulolibre.articulolibre.entity.Pedido;
import com.articulolibre.articulolibre.repository.ArticuloRepository;
import com.articulolibre.articulolibre.repository.ClienteRepository;
import com.articulolibre.articulolibre.repository.PedidoRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import java.math.BigDecimal;
import java.util.List;

@Configuration
@Profile("!test")
public class DataInitializer {

    @Bean
    CommandLineRunner inicializarDatos(
            ArticuloRepository articuloRepository,
            ClienteRepository clienteRepository,
            PedidoRepository pedidoRepository
    ) {
        return args -> {
            if (articuloRepository.count() > 0 || clienteRepository.count() > 0) {
                return;
            }

            List<Articulo> articulos = articuloRepository.saveAll(List.of(
                    new Articulo(
                            "Audífonos Inalámbricos Bluetooth ANC",
                            "Cancelación activa de ruido, hasta 30 horas de batería y estuche de carga rápida.",
                            new BigDecimal("189900.00"),
                            18,
                            true,
                            null
                    ),
                    new Articulo(
                            "Teclado Mecánico Compacto 65% RGB",
                            "Switches táctiles silenciosos, retroiluminación RGB y cable USB-C desmontable.",
                            new BigDecimal("245000.00"),
                            12,
                            true,
                            null
                    ),
                    new Articulo(
                            "Mouse Ergonómico Inalámbrico Pro",
                            "Sensor óptico de alta precisión hasta 4000 DPI con conexión dual Bluetooth/USB.",
                            new BigDecimal("89900.00"),
                            25,
                            false,
                            null
                    ),
                    new Articulo(
                            "Monitor IPS 24 Pulgadas Full HD 100Hz",
                            "Panel antirreflejo sin bordes ideal para estudio, oficina y programación.",
                            new BigDecimal("549000.00"),
                            7,
                            true,
                            null
                    ),
                    new Articulo(
                            "Mochila Antirrobo para Portátil 15.6\"",
                            "Tela impermeable con puerto USB externo y compartimento acolchado.",
                            new BigDecimal("119000.00"),
                            15,
                            true,
                            null
                    ),
                    new Articulo(
                            "Lámpara LED de Escritorio Regulable",
                            "Tres temperaturas de color, brazo articulado y control táctil.",
                            new BigDecimal("64500.00"),
                            30,
                            false,
                            null
                    )
            ));

            List<Cliente> clientes = clienteRepository.saveAll(List.of(
                    new Cliente(
                            "Camila Torres",
                            "camila.torres@ejemplo.com",
                            "3001234567",
                            "Calle 45 #12-30, Bogotá"
                    ),
                    new Cliente(
                            "Mateo Rojas",
                            "mateo.rojas@ejemplo.com",
                            "3109876543",
                            "Carrera 70 #24-15, Medellín"
                    )
            ));

            Articulo primero = articulos.getFirst();
            primero.descontarStock(1);
            articuloRepository.save(primero);
            pedidoRepository.save(new Pedido(clientes.getFirst(), primero, 1));
        };
    }
}
