package com.isil.edu.pe.spedidos.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.verify;

import com.isil.edu.pe.spedidos.entity.Pedido;
import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.repository.PedidoRepository;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import com.isil.edu.pe.spedidos.repository.model.PedidoRevision;
import java.math.BigDecimal;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.bean.override.mockito.MockitoSpyBean;

/**
 * PA4: pruebas de integración con H2 de la transacción de revisión.
 */
@SpringBootTest
@ActiveProfiles("test")
class PedidoRevisionServiceIntegrationTest {

  @Autowired
  private PedidoRevisionService revisionService;

  @Autowired
  private PedidoRepository pedidoRepository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @MockitoSpyBean
  private PedidoRevisionJdbcRepository revisionRepositorySpy;

  @BeforeEach
  void setUp() {
    limpiarTablas();
  }

  @AfterEach
  void tearDown() {
    limpiarTablas();
  }

  @Test
  @DisplayName("Commit: una revisión válida marca revisado=true y crea una sola fila en pedido_revision")
  void confirmaRevisionValida() {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();

    // Ejecutar (Act)
    PedidoRevision revision = revisionService.revisar(pedido.getId(), "  Stock y precio verificados  ");

    // Verificar (Assert)
    assertNotNull(revision.id());
    assertEquals("Stock y precio verificados", revision.observacion());
    assertTrue(consultarRevisado(pedido.getId()));
    assertEquals(1, contarRevisiones(pedido.getId()));
  }

  @Test
  @DisplayName("Rollback: si falla el INSERT de pedido_revision, el UPDATE de pedido se revierte")
  void revierteUpdateSiFallaInsert() {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();
    doThrow(new DataIntegrityViolationException("Fallo simulado en INSERT pedido_revision"))
        .when(revisionRepositorySpy).insertarRevision(anyLong(), anyString(), any(LocalDateTime.class));

    // Ejecutar (Act)
    assertThrows(DataIntegrityViolationException.class,
        () -> revisionService.revisar(pedido.getId(), "Revisión que debe revertirse"));

    // Verificar (Assert): el UPDATE sí se ejecutó, pero no quedó confirmado
    verify(revisionRepositorySpy).marcarComoRevisado(pedido.getId());
    assertFalse(consultarRevisado(pedido.getId()));
    assertEquals(0, contarRevisiones(pedido.getId()));
  }

  @Test
  @DisplayName("Rollback real: la restricción UNIQUE rechaza el INSERT y revisado conserva false")
  void revierteUpdateSiUniqueRechazaInsert() {
    // Preparar (Arrange): dato inconsistente a propósito, ya existe una fila para el pedido
    Pedido pedido = crearPedidoPendiente();
    jdbcTemplate.update(
        "INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision) VALUES (?, ?, ?)",
        pedido.getId(), "Fila previa", Timestamp.valueOf(LocalDateTime.now()));

    // Ejecutar (Act)
    assertThrows(PedidoYaRevisadoException.class,
        () -> revisionService.revisar(pedido.getId(), "Segunda revisión"));

    // Verificar (Assert)
    assertFalse(consultarRevisado(pedido.getId()));
    assertEquals(1, contarRevisiones(pedido.getId()));
  }

  @Test
  @DisplayName("Revisión duplicada: la segunda operación se rechaza sin crear otra fila")
  void rechazaSegundaRevisionDelMismoPedido() {
    // Preparar (Arrange)
    Pedido pedido = crearPedidoPendiente();
    revisionService.revisar(pedido.getId(), "Primera revisión");

    // Ejecutar (Act)
    PedidoYaRevisadoException error = assertThrows(PedidoYaRevisadoException.class,
        () -> revisionService.revisar(pedido.getId(), "Segunda revisión"));

    // Verificar (Assert)
    assertTrue(error.getMessage().contains("ya fue revisado"));
    assertEquals(1, contarRevisiones(pedido.getId()));
    assertEquals("Primera revisión", jdbcTemplate.queryForObject(
        "SELECT observacion FROM pedido_revision WHERE pedido_id = ?", String.class, pedido.getId()));
  }

  @Test
  @DisplayName("ID no registrado: responde PedidoNoEncontradoException sin escrituras")
  void rechazaPedidoInexistenteSinEscrituras() {
    // Preparar (Arrange)
    long idInexistente = 999_999L;

    // Ejecutar (Act)
    assertThrows(PedidoNoEncontradoException.class,
        () -> revisionService.revisar(idInexistente, "No debe guardarse"));

    // Verificar (Assert)
    assertEquals(0, jdbcTemplate.queryForObject("SELECT COUNT(*) FROM pedido_revision", Integer.class));
  }

  private Pedido crearPedidoPendiente() {
    Pedido pedido = new Pedido("Ana Torres", "LAP-001", "Laptop",
        new BigDecimal("2500.00"), 1, new BigDecimal("2500.00"));
    return pedidoRepository.saveAndFlush(pedido);
  }

  private boolean consultarRevisado(Long pedidoId) {
    return Boolean.TRUE.equals(jdbcTemplate.queryForObject(
        "SELECT revisado FROM pedido WHERE id = ?", Boolean.class, pedidoId));
  }

  private int contarRevisiones(Long pedidoId) {
    Integer total = jdbcTemplate.queryForObject(
        "SELECT COUNT(*) FROM pedido_revision WHERE pedido_id = ?", Integer.class, pedidoId);
    return total == null ? 0 : total;
  }

  private void limpiarTablas() {
    jdbcTemplate.update("DELETE FROM pedido_revision");
    jdbcTemplate.update("DELETE FROM pedido");
  }
}
