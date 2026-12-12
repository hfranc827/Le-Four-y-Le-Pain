package com.ventacomida.backend;

import com.ventacomida.backend.dto.request.*;
import com.ventacomida.backend.enums.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Set;

import static org.hamcrest.Matchers.*;
import static org.junit.jupiter.api.Assertions.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class FlujoCompletoApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void flujoCompletoSeguridadCatalogoCarritoPedidosPagosYReportes() throws Exception {
        // 1. Acceso sin autenticación a endpoints protegidos -> 401
        mockMvc.perform(get("/api/carrito"))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/productos"))
                .andExpect(status().isUnauthorized());

        // 2. Registro de cliente A y cliente B
        String tokenClienteA = registrarYExtraerToken(
                "Carlos", "Mendoza", "carlos.flow@test.com", "Clave1234!", "999111222"
        );
        String tokenClienteB = registrarYExtraerToken(
                "Maria", "Lopez", "maria.flow@test.com", "Clave1234!", "999333444"
        );

        // Correo duplicado -> 409
        mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RegistroRequest(
                                "Otro", "Usuario", "CARLOS.FLOW@test.com", "Clave1234!", "999000111"
                        ))))
                .andExpect(status().isConflict());

        // 3. Usuario normal NO puede acceder a endpoints administrativos -> 403
        mockMvc.perform(post("/api/admin/categorias")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoriaRequest("Pizzas", "Desc", true))))
                .andExpect(status().isForbidden());

        mockMvc.perform(get("/api/admin/reportes/resumen")
                        .header("Authorization", "Bearer " + tokenClienteA))
                .andExpect(status().isForbidden());

        // 4. Login administrador pre-creado
        String tokenAdmin = loginYExtraerToken("admin@test.local", "AdminTest123!");

        // 5. Cambio de contraseña desde perfil + validación de contraseña actual
        mockMvc.perform(patch("/api/perfil/password")
                        .header("Authorization", "Bearer " + tokenClienteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambiarPasswordRequest("Incorrecta!", "NuevaClave123!"))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/perfil/password")
                        .header("Authorization", "Bearer " + tokenClienteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CambiarPasswordRequest("Clave1234!", "NuevaClave123!"))))
                .andExpect(status().isNoContent());

        // Token anterior queda revocado tras cambiar contraseña -> 401
        mockMvc.perform(get("/api/perfil")
                        .header("Authorization", "Bearer " + tokenClienteB))
                .andExpect(status().isUnauthorized());

        tokenClienteB = loginYExtraerToken("maria.flow@test.com", "NuevaClave123!");

        // 6. Admin crea categorías, personalizaciones y productos
        Long catPizzasId = crearCategoria(tokenAdmin, "Pizzas", "Pizzas al horno");
        Long catBurgersId = crearCategoria(tokenAdmin, "Hamburguesas", "A la parrilla");

        Long grupoTamanoId = crearGrupo(tokenAdmin, "Tamaño Pizza", TipoSeleccion.UNICA, true);
        Long opcionMedianaId = crearOpcion(tokenAdmin, grupoTamanoId, "Mediana", new BigDecimal("0.00"));
        Long opcionFamiliarId = crearOpcion(tokenAdmin, grupoTamanoId, "Familiar", new BigDecimal("15.00"));

        Long grupoExtrasPizzaId = crearGrupo(tokenAdmin, "Ingredientes Extra", TipoSeleccion.MULTIPLE, false);
        Long opcionExtraQuesoId = crearOpcion(tokenAdmin, grupoExtrasPizzaId, "Extra Queso", new BigDecimal("6.00"));

        Long grupoExtrasBurgerId = crearGrupo(tokenAdmin, "Extras Hamburguesa", TipoSeleccion.MULTIPLE, false);
        Long opcionTocinoId = crearOpcion(tokenAdmin, grupoExtrasBurgerId, "Tocino", new BigDecimal("5.00"));

        Long pizzaAmericanaId = crearProducto(tokenAdmin, new ProductoRequest(
                catPizzasId, "Pizza Americana", "Jamón y queso", new BigDecimal("30.00"),
                "https://img.test/pizza.jpg", true, true, true, Set.of(grupoTamanoId, grupoExtrasPizzaId)
        ));

        Long pizzaAgotadaId = crearProducto(tokenAdmin, new ProductoRequest(
                catPizzasId, "Pizza Agotada", "Sin stock", new BigDecimal("28.00"),
                null, false, true, false, Set.of(grupoTamanoId)
        ));

        crearProducto(tokenAdmin, new ProductoRequest(
                catBurgersId, "Burger Clásica", "Carne 180g", new BigDecimal("22.00"),
                null, true, true, false, Set.of(grupoExtrasBurgerId)
        ));

        // No se puede eliminar categoría con productos asociados -> 409
        mockMvc.perform(delete("/api/admin/categorias/" + catPizzasId)
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isConflict());

        // 7. Consulta pública de catálogo con búsqueda y rango de precio
        mockMvc.perform(get("/api/catalogo/productos")
                        .param("categoriaId", catPizzasId.toString())
                        .param("precioMin", "29.00"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andExpect(jsonPath("$.content[0].nombre").value("Pizza Americana"));

        // 8. Validaciones de carrito: producto agotado, opción no habilitada y grupo obligatorio
        mockMvc.perform(post("/api/carrito/items")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarritoItemRequest(
                                pizzaAgotadaId, 1, Set.of(opcionMedianaId), null
                        ))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/carrito/items")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarritoItemRequest(
                                pizzaAmericanaId, 1, Set.of(opcionMedianaId, opcionTocinoId), null
                        ))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/carrito/items")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarritoItemRequest(
                                pizzaAmericanaId, 1, Set.of(opcionExtraQuesoId), null
                        ))))
                .andExpect(status().isBadRequest());

        // Agregar producto válido al carrito (2 * (30 + 15 + 6) = 102.00)
        mockMvc.perform(post("/api/carrito/items")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarritoItemRequest(
                                pizzaAmericanaId, 2, Set.of(opcionFamiliarId, opcionExtraQuesoId), "Bien cocida"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.subtotal").value(102.00))
                .andExpect(jsonPath("$.cantidadTotalProductos").value(2));

        // 9. Promociones: crear promo vigente y promo expirada
        LocalDateTime ahora = LocalDateTime.now();
        mockMvc.perform(post("/api/admin/promociones")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PromocionRequest(
                                "10% Pizzas", "Descuento del 10%", "PIZZA10",
                                TipoDescuento.PORCENTAJE, new BigDecimal("10.00"), new BigDecimal("50.00"),
                                ahora.minusDays(1), ahora.plusDays(5), true, null, Set.of(catPizzasId)
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/admin/promociones")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new PromocionRequest(
                                "Promo Expirada", "Vencida", "VIEJA",
                                TipoDescuento.MONTO_FIJO, new BigDecimal("10.00"), BigDecimal.ZERO,
                                ahora.minusDays(10), ahora.minusDays(1), true, null, null
                        ))))
                .andExpect(status().isCreated());

        mockMvc.perform(post("/api/carrito/validar-promocion")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .param("codigo", "VIEJA"))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/carrito/validar-promocion")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .param("codigo", "PIZZA10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.descuentoCalculado").value(10.20));

        // 10. Pedido DELIVERY sin dirección -> 400
        mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CrearPedidoRequest(
                                ModalidadEntrega.DELIVERY, null, null, null, false, null, "PIZZA10", null
                        ))))
                .andExpect(status().isBadRequest());

        // Crear pedido DELIVERY válido (total esperado: 102.00 - 10.20 = 91.80)
        MvcResult pedidoRes = mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CrearPedidoRequest(
                                ModalidadEntrega.DELIVERY, null, "Av. Los Olivos 450", "Frente al parque",
                                true, "Casa", "PIZZA10", "Tocar timbre"
                        ))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE_CONFIRMACION"))
                .andExpect(jsonPath("$.subtotal").value(102.00))
                .andExpect(jsonPath("$.descuento").value(10.20))
                .andExpect(jsonPath("$.total").value(91.80))
                .andExpect(jsonPath("$.detalles", hasSize(1)))
                .andExpect(jsonPath("$.historialEstados", hasSize(1)))
                .andReturn();

        Long pedidoId = objectMapper.readTree(pedidoRes.getResponse().getContentAsString()).get("id").asLong();

        // Carrito quedó vacío y dirección quedó guardada
        mockMvc.perform(get("/api/carrito").header("Authorization", "Bearer " + tokenClienteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items", hasSize(0)));

        mockMvc.perform(get("/api/perfil/direcciones").header("Authorization", "Bearer " + tokenClienteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)))
                .andExpect(jsonPath("$[0].alias").value("Casa"));

        // 11. Integridad histórica: cambiar precio del producto no altera el pedido ya creado
        mockMvc.perform(put("/api/admin/productos/" + pizzaAmericanaId)
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ProductoRequest(
                                catPizzasId, "Pizza Americana", "Nuevo precio", new BigDecimal("45.00"),
                                null, true, true, true, Set.of(grupoTamanoId, grupoExtrasPizzaId)
                        ))))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/pedidos/" + pedidoId)
                        .header("Authorization", "Bearer " + tokenClienteA))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.total").value(91.80))
                .andExpect(jsonPath("$.detalles[0].precioUnitarioBase").value(30.00));

        // 12. Protección de datos entre usuarios -> 403
        mockMvc.perform(get("/api/pedidos/" + pedidoId)
                        .header("Authorization", "Bearer " + tokenClienteB))
                .andExpect(status().isForbidden());

        mockMvc.perform(post("/api/pagos/simulado/iniciar")
                        .header("Authorization", "Bearer " + tokenClienteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IniciarPagoSimuladoRequest(pedidoId, MetodoPago.TARJETA_SIMULADA))))
                .andExpect(status().isForbidden());

        // 13. Flujo de pago simulado (fallo -> reintento -> éxito -> bloqueo duplicado)
        MvcResult pagoFallidoRes = mockMvc.perform(post("/api/pagos/simulado/iniciar")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IniciarPagoSimuladoRequest(pedidoId, MetodoPago.TARJETA_SIMULADA))))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.estado").value("PENDIENTE"))
                .andExpect(jsonPath("$.esSimulado").value(true))
                .andReturn();

        Long pagoFallidoId = objectMapper.readTree(pagoFallidoRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/pagos/simulado/" + pagoFallidoId + "/confirmar")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConfirmarPagoSimuladoRequest(false, "Fondos insuficientes simulados"))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("FALLIDO"));

        MvcResult pagoOkRes = mockMvc.perform(post("/api/pagos/simulado/iniciar")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IniciarPagoSimuladoRequest(pedidoId, MetodoPago.BILLETERA_SIMULADA))))
                .andExpect(status().isCreated())
                .andReturn();

        Long pagoOkId = objectMapper.readTree(pagoOkRes.getResponse().getContentAsString()).get("id").asLong();

        mockMvc.perform(post("/api/pagos/simulado/" + pagoOkId + "/confirmar")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConfirmarPagoSimuladoRequest(true, null))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.estado").value("PAGADO"))
                .andExpect(jsonPath("$.monto").value(91.80));

        // Evitar pago simulado duplicado confirmado -> 409
        mockMvc.perform(post("/api/pagos/simulado/iniciar")
                        .header("Authorization", "Bearer " + tokenClienteA)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new IniciarPagoSimuladoRequest(pedidoId, MetodoPago.EFECTIVO_SIMULADO))))
                .andExpect(status().isConflict());

        // 14. Transiciones de estado de pedido DELIVERY
        for (EstadoPedido siguiente : new EstadoPedido[]{
                EstadoPedido.CONFIRMADO,
                EstadoPedido.EN_PREPARACION,
                EstadoPedido.LISTO_PARA_ENTREGA,
                EstadoPedido.EN_CAMINO,
                EstadoPedido.ENTREGADO
        }) {
            mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/estado")
                            .header("Authorization", "Bearer " + tokenAdmin)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new ActualizarEstadoPedidoRequest(siguiente, "Avance a " + siguiente))))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.estado").value(siguiente.name()));
        }

        // Pedido entregado no puede regresar a estado anterior -> 400
        mockMvc.perform(patch("/api/admin/pedidos/" + pedidoId + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActualizarEstadoPedidoRequest(EstadoPedido.EN_PREPARACION, "Retroceso"))))
                .andExpect(status().isBadRequest());

        // 15. Pedido RECOJO_LOCAL no puede pasar a EN_CAMINO
        mockMvc.perform(post("/api/carrito/items")
                        .header("Authorization", "Bearer " + tokenClienteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CarritoItemRequest(
                                pizzaAmericanaId, 1, Set.of(opcionMedianaId), null
                        ))))
                .andExpect(status().isCreated());

        MvcResult recojoRes = mockMvc.perform(post("/api/pedidos")
                        .header("Authorization", "Bearer " + tokenClienteB)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CrearPedidoRequest(
                                ModalidadEntrega.RECOJO_LOCAL, null, null, null, false, null, null, null
                        ))))
                .andExpect(status().isCreated())
                .andReturn();

        Long recojoId = objectMapper.readTree(recojoRes.getResponse().getContentAsString()).get("id").asLong();
        for (EstadoPedido siguiente : new EstadoPedido[]{
                EstadoPedido.CONFIRMADO,
                EstadoPedido.EN_PREPARACION,
                EstadoPedido.LISTO_PARA_ENTREGA
        }) {
            mockMvc.perform(patch("/api/admin/pedidos/" + recojoId + "/estado")
                            .header("Authorization", "Bearer " + tokenAdmin)
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(new ActualizarEstadoPedidoRequest(siguiente, null))))
                    .andExpect(status().isOk());
        }

        mockMvc.perform(patch("/api/admin/pedidos/" + recojoId + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActualizarEstadoPedidoRequest(EstadoPedido.EN_CAMINO, null))))
                .andExpect(status().isBadRequest());

        mockMvc.perform(patch("/api/admin/pedidos/" + recojoId + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ActualizarEstadoPedidoRequest(EstadoPedido.ENTREGADO, null))))
                .andExpect(status().isOk());

        // 16. Reportes, pagos admin, config negocio, clientes y logout
        mockMvc.perform(get("/api/admin/pagos")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(2)));

        mockMvc.perform(get("/api/admin/reportes/resumen")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalPedidos").value(2))
                .andExpect(jsonPath("$.importePagosSimuladosPagados").value(91.80))
                .andExpect(jsonPath("$.notaPagosSimulados", containsString("simulados")));

        mockMvc.perform(get("/api/admin/reportes/exportar")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Type", containsString("text/csv")));

        mockMvc.perform(put("/api/admin/negocio")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConfiguracionNegocioRequest(
                                "Pizza & Burger Central", "https://img.test/logo.png", "999888777",
                                "hola@negocio.com", "Calle Mayor 100", "Sabor artesanal"
                        ))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nombreComercial").value("Pizza & Burger Central"));

        // Logout invalida token
        mockMvc.perform(post("/api/auth/logout")
                        .header("Authorization", "Bearer " + tokenClienteB))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/perfil")
                        .header("Authorization", "Bearer " + tokenClienteB))
                .andExpect(status().isUnauthorized());

        // Desactivar cliente conserva su historial y bloquea su token
        MvcResult clientesRes = mockMvc.perform(get("/api/admin/clientes")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .param("buscar", "carlos.flow"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content", hasSize(1)))
                .andReturn();
        Long clienteAId = objectMapper.readTree(clientesRes.getResponse().getContentAsString())
                .get("content").get(0).get("id").asLong();

        mockMvc.perform(patch("/api/admin/clientes/" + clienteAId + "/estado")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .param("activo", "false"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.activo").value(false));

        mockMvc.perform(get("/api/perfil")
                        .header("Authorization", "Bearer " + tokenClienteA))
                .andExpect(status().isUnauthorized());

        mockMvc.perform(get("/api/admin/clientes/" + clienteAId + "/pedidos")
                        .header("Authorization", "Bearer " + tokenAdmin))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(1)));
    }

    private String registrarYExtraerToken(
            String nombres, String apellidos, String email, String password, String telefono
    ) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/registro")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new RegistroRequest(nombres, apellidos, email, password, telefono)
                        )))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.usuario.rol").value("USUARIO"))
                .andReturn();
        JsonNode json = objectMapper.readTree(result.getResponse().getContentAsString());
        assertNotNull(json.get("token").asString());
        return json.get("token").asString();
    }

    private String loginYExtraerToken(String email, String password) throws Exception {
        MvcResult result = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest(email, password))))
                .andExpect(status().isOk())
                .andReturn();
        return objectMapper.readTree(result.getResponse().getContentAsString()).get("token").asString();
    }

    private Long crearCategoria(String tokenAdmin, String nombre, String descripcion) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/admin/categorias")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CategoriaRequest(nombre, descripcion, true))))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long crearGrupo(String tokenAdmin, String nombre, TipoSeleccion tipo, boolean obligatorio) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/admin/personalizaciones/grupos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new GrupoPersonalizacionRequest(nombre, null, tipo, obligatorio, true)
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long crearOpcion(String tokenAdmin, Long grupoId, String nombre, BigDecimal precio) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/admin/personalizaciones/grupos/" + grupoId + "/opciones")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new OpcionPersonalizacionRequest(nombre, precio, true)
                        )))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }

    private Long crearProducto(String tokenAdmin, ProductoRequest request) throws Exception {
        MvcResult res = mockMvc.perform(post("/api/admin/productos")
                        .header("Authorization", "Bearer " + tokenAdmin)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn();
        return objectMapper.readTree(res.getResponse().getContentAsString()).get("id").asLong();
    }
}
