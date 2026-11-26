package com.isil.edu.pe.spedidos.controller;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.security.test.web.servlet.setup.SecurityMockMvcConfigurers.springSecurity;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.flash;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.model;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.view;

import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteClient;
import com.isil.edu.pe.spedidos.client.reportes.PedidoReporteNoDisponibleException;
import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.entity.Pedido;
import com.isil.edu.pe.spedidos.repository.PedidoRepository;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * PA4: integración Spring MVC + Service + JDBC (H2) de la supervisión.
 * Solo se simula el cliente HTTP de pedidos-reportes-service.
 */
@SpringBootTest
@ActiveProfiles("test")
class SupervisionPedidoControllerTest {

  private MockMvc mockMvc;

  @Autowired
  private WebApplicationContext context;

  @Autowired
  private PedidoRepository pedidoRepository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @MockitoBean
  private PedidoReporteClient reporteClient;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).apply(springSecurity()).build();
    limpiarTablas();
    when(reporteClient.listarRevisiones(anyString())).thenReturn(List.of());
    when(reporteClient.obtenerEstadisticasRevision())
        .thenReturn(new EstadisticasRevisionResponse(0, 0, 0, BigDecimal.ZERO));
  }

  @AfterEach
  void tearDown() {
    limpiarTablas();
  }

  @Test
  @DisplayName("MVC: POST válido de OPERADOR con CSRF guarda la revisión y aplica PRG")
  void revisaPedidoYRedirigeConPrg() throws Exception {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();

    // Ejecutar y verificar la respuesta HTTP (Act + Assert)
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedido.getId())
            .param("observacion", "Pedido conforme")
            .with(user("operador").roles("OPERADOR"))
            .with(csrf()))
        .andExpect(status().isFound())
        .andExpect(redirectedUrl("/supervision/pedidos?revisado=" + pedido.getId()))
        .andExpect(flash().attributeExists("exito"));

    // Verificar los datos (Assert)
    assertTrue(consultarRevisado(pedido.getId()));
    assertEquals(1, contarRevisiones());
  }

  @Test
  @DisplayName("Seguridad: POST sin token CSRF responde 403 y no modifica el pedido")
  void rechazaPostSinCsrf() throws Exception {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();

    // Ejecutar y verificar (Act + Assert)
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedido.getId())
            .param("observacion", "Sin CSRF")
            .with(user("operador").roles("OPERADOR")))
        .andExpect(status().isForbidden());
    assertFalse(consultarRevisado(pedido.getId()));
    assertEquals(0, contarRevisiones());
  }

  @Test
  @DisplayName("Seguridad: el rol CONSULTA no puede revisar pedidos")
  void rechazaRevisionDelRolConsulta() throws Exception {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();

    // Ejecutar y verificar (Act + Assert)
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedido.getId())
            .param("observacion", "Intento de consulta")
            .with(user("consulta").roles("CONSULTA"))
            .with(csrf()))
        .andExpect(status().isForbidden());
    assertEquals(0, contarRevisiones());
  }

  @Test
  @DisplayName("MVC: segunda revisión del mismo pedido responde 409 con mensaje en la vista")
  void responde409EnRevisionDuplicada() throws Exception {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();
    revisar(pedido.getId(), "Primera");

    // Ejecutar y verificar (Act + Assert)
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedido.getId())
            .param("observacion", "Segunda")
            .with(user("operador").roles("OPERADOR"))
            .with(csrf()))
        .andExpect(status().isConflict())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attributeExists("error"));
    assertEquals(1, contarRevisiones());
  }

  @Test
  @DisplayName("MVC: observación vacía responde 400 y un ID no registrado responde 404")
  void responde400Y404() throws Exception {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();

    // Ejecutar y verificar (Act + Assert)
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedido.getId())
            .param("observacion", " ")
            .with(user("operador").roles("OPERADOR"))
            .with(csrf()))
        .andExpect(status().isBadRequest())
        .andExpect(model().attribute("error", "La observación de la revisión es obligatoria."));
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", 999_999L)
            .param("observacion", "No existe")
            .with(user("operador").roles("OPERADOR"))
            .with(csrf()))
        .andExpect(status().isNotFound());
    assertEquals(0, contarRevisiones());
  }

  @Test
  @DisplayName("Indisponibilidad: si cae pedidos-reportes-service la vista responde 503 sin traza técnica")
  void muestraAvisoSiCaeServicioDeReportes() throws Exception {
    // Preparar (Arrange)
    when(reporteClient.obtenerEstadisticasRevision()).thenThrow(new PedidoReporteNoDisponibleException(
        "pedidos-reportes-service no está disponible. Verifique que se ejecute en el puerto 8083.",
        new RuntimeException("Connection refused")));

    // Ejecutar y verificar (Act + Assert)
    mockMvc.perform(get("/supervision/pedidos").with(user("consulta").roles("CONSULTA")))
        .andExpect(status().isServiceUnavailable())
        .andExpect(view().name("supervision-pedidos"))
        .andExpect(model().attribute("servicioDisponible", false))
        .andExpect(model().attribute("pedidos", List.of()));
  }

  private void revisar(Long pedidoId, String observacion) throws Exception {
    mockMvc.perform(post("/supervision/pedidos/{id}/revisar", pedidoId)
        .param("observacion", observacion)
        .with(user("operador").roles("OPERADOR"))
        .with(csrf()));
  }

  private Pedido crearPedidoPendiente() {
    return pedidoRepository.saveAndFlush(new Pedido("Carlos Perez", "MON-001", "Monitor",
        new BigDecimal("850.00"), 2, new BigDecimal("1700.00")));
  }

  private boolean consultarRevisado(Long pedidoId) {
    return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
        "SELECT revisado FROM pedido WHERE id = ?", Boolean.class, pedidoId));
  }

  private int contarRevisiones() {
    Integer total = jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedido_revision", Integer.class);
    return total == null ? 0 : total;
  }

  private void limpiarTablas() {
    jdbcTemplate.update("DELETE FROM pedido_revision");
    jdbcTemplate.update("DELETE FROM pedido");
  }
}
