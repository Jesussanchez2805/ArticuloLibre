package com.articulolibre.articulolibre;

import com.articulolibre.articulolibre.dto.ArticuloRequest;
import com.articulolibre.articulolibre.dto.ArticuloResponse;
import com.articulolibre.articulolibre.dto.ClienteRequest;
import com.articulolibre.articulolibre.dto.ClienteResponse;
import com.articulolibre.articulolibre.dto.PedidoRequest;
import com.articulolibre.articulolibre.dto.PedidoResponse;
import com.articulolibre.articulolibre.entity.Pedido;
import com.articulolibre.articulolibre.repository.ArticuloRepository;
import com.articulolibre.articulolibre.repository.ClienteRepository;
import com.articulolibre.articulolibre.repository.PedidoRepository;
import com.articulolibre.articulolibre.service.ArticuloService;
import com.articulolibre.articulolibre.service.ClienteService;
import com.articulolibre.articulolibre.service.PedidoService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@ActiveProfiles("test")
class ArticuloLibreApplicationTests {

    @Autowired
    private WebApplicationContext context;

    @Autowired
    private ArticuloService articuloService;

    @Autowired
    private ClienteService clienteService;

    @Autowired
    private PedidoService pedidoService;

    @Autowired
    private PedidoRepository pedidoRepository;

    @Autowired
    private ArticuloRepository articuloRepository;

    @Autowired
    private ClienteRepository clienteRepository;

    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
        pedidoRepository.deleteAll();
        articuloRepository.deleteAll();
        clienteRepository.deleteAll();
    }

    @Test
    void flujoCompletoDeArticuloClienteYPedido() {
        ArticuloResponse articulo = articuloService.crear(new ArticuloRequest(
                "Mouse Gamer",
                "Mouse óptico inalámbrico",
                new BigDecimal("100.00"),
                5,
                true,
                null
        ));

        ClienteResponse cliente = clienteService.crear(new ClienteRequest(
                "Laura Gómez",
                "laura@ejemplo.com",
                "3005551234",
                "Calle 10 #5-20"
        ));

        PedidoResponse pedido = pedidoService.crear(new PedidoRequest(cliente.id(), articulo.id(), 2));
        assertThat(pedido.total()).isEqualByComparingTo("200.00");
        assertThat(pedido.estado()).isEqualTo(Pedido.Estado.PENDIENTE);
        assertThat(articuloService.buscarPorId(articulo.id()).stock()).isEqualTo(3);

        PedidoResponse cancelado = pedidoService.actualizarEstado(pedido.id(), Pedido.Estado.CANCELADO);
        assertThat(cancelado.estado()).isEqualTo(Pedido.Estado.CANCELADO);
        assertThat(articuloService.buscarPorId(articulo.id()).stock()).isEqualTo(5);
    }

    @Test
    void rechazaStockInsuficienteYCorreoDuplicado() {
        ArticuloResponse articulo = articuloService.crear(new ArticuloRequest(
                "Teclado",
                null,
                new BigDecimal("50.00"),
                1,
                false,
                null
        ));
        ClienteResponse cliente = clienteService.crear(new ClienteRequest(
                "Carlos Pérez",
                "carlos@ejemplo.com",
                null,
                null
        ));

        assertThatThrownBy(() -> pedidoService.crear(new PedidoRequest(cliente.id(), articulo.id(), 3)))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Stock insuficiente");

        assertThatThrownBy(() -> clienteService.crear(new ClienteRequest(
                "Otro Carlos",
                "CARLOS@ejemplo.com",
                null,
                null
        )))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Ya existe un cliente");
    }

    @Test
    void endpointsRestRespondenCorrectamente() throws Exception {
        mockMvc.perform(post("/api/articulos")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "nombre": "Monitor 24",
                                  "descripcion": "Full HD",
                                  "precio": 500.00,
                                  "stock": 4,
                                  "envioGratis": true
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nombre").value("Monitor 24"));

        mockMvc.perform(get("/api/articulos").param("buscar", "monitor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1));

        mockMvc.perform(get("/"))
                .andExpect(status().isOk());
    }
}
