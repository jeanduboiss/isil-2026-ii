package com.isil.edu.pe.pedidos.reportes.controller;

import static org.hamcrest.Matchers.hasSize;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;

/**
 * PA4: contrato REST de los recursos nuevos (Controller + Service + JDBC + H2).
 */
@SpringBootTest
class PedidoRevisionReporteControllerTest {

  private MockMvc mockMvc;

  @Autowired
  private WebApplicationContext context;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @BeforeEach
  void setUp() {
    mockMvc = MockMvcBuilders.webAppContextSetup(context).build();
    jdbcTemplate.update("DELETE FROM pedido_revision");
    jdbcTemplate.update("DELETE FROM pedido");
    jdbcTemplate.update("""
        INSERT INTO pedido (id, cliente, producto_codigo, producto_nombre, precio_unitario,
                            cantidad, total, fecha, revisado)
        VALUES (10, 'Ana Torres', 'LAP-001', 'Laptop', 2500.00, 1, 2500.00, CURRENT_TIMESTAMP, TRUE),
               (11, 'Luis Quispe', 'TEC-001', 'Teclado', 120.00, 1, 120.00, CURRENT_TIMESTAMP, FALSE)
        """);
    jdbcTemplate.update("""
        INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
        VALUES (10, 'Conforme', CURRENT_TIMESTAMP)
        """);
  }

  @Test
  @DisplayName("GET /revisiones?estado=REVISADO responde 200 con observación y fecha de revisión")
  void devuelveRevisadosEnJson() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "REVISADO"))
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON))
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id").value(10))
        .andExpect(jsonPath("$[0].revisado").value(true))
        .andExpect(jsonPath("$[0].observacion").value("Conforme"))
        .andExpect(jsonPath("$[0].fechaRevision").exists());
  }

  @Test
  @DisplayName("GET /revisiones?estado=PENDIENTE no incluye campos de revisión")
  void devuelvePendientesSinCamposDeRevision() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "PENDIENTE"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$", hasSize(1)))
        .andExpect(jsonPath("$[0].id").value(11))
        .andExpect(jsonPath("$[0].revisado").value(false))
        .andExpect(jsonPath("$[0].observacion").doesNotExist());
  }

  @Test
  @DisplayName("GET /revisiones?estado=OTRO responde 400 con ProblemDetail")
  void responde400SiEstadoDesconocido() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/revisiones").param("estado", "OTRO"))
        .andExpect(status().isBadRequest())
        .andExpect(jsonPath("$.title").value("Parámetro inválido"))
        .andExpect(jsonPath("$.status").value(400));
  }

  @Test
  @DisplayName("GET /estadisticas/revisiones responde 200 con los cuatro indicadores")
  void devuelveEstadisticasDeRevision() throws Exception {
    mockMvc.perform(get("/api/v1/pedidos/estadisticas/revisiones"))
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.totalPedidos").value(2))
        .andExpect(jsonPath("$.totalRevisados").value(1))
        .andExpect(jsonPath("$.totalPendientes").value(1))
        .andExpect(jsonPath("$.porcentajeRevisado").value(50.0));
  }
}
