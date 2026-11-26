package com.isil.edu.pe.pedidos.reportes.repository;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.isil.edu.pe.pedidos.reportes.repository.projection.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.jdbc.core.JdbcTemplate;

/**
 * PA4: consultas JDBC de revisión ejecutadas sobre H2.
 */
@SpringBootTest
class PedidoRevisionReporteJdbcRepositoryTest {

  @Autowired
  private PedidoRevisionReporteJdbcRepository repository;

  @Autowired
  private JdbcTemplate jdbcTemplate;

  @BeforeEach
  void setUp() {
    jdbcTemplate.update("DELETE FROM pedido_revision");
    jdbcTemplate.update("DELETE FROM pedido");
    jdbcTemplate.update("""
        INSERT INTO pedido (id, cliente, producto_codigo, producto_nombre, precio_unitario,
                            cantidad, total, fecha, revisado)
        VALUES (1, 'Ana Torres', 'LAP-001', 'Laptop', 2500.00, 1, 2500.00, CURRENT_TIMESTAMP, TRUE),
               (2, 'Carlos Perez', 'MON-001', 'Monitor', 850.00, 2, 1700.00, CURRENT_TIMESTAMP, FALSE),
               (3, 'Luis Quispe', 'TEC-001', 'Teclado', 120.00, 1, 120.00, CURRENT_TIMESTAMP, FALSE)
        """);
    jdbcTemplate.update("""
        INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
        VALUES (1, 'Stock verificado', CURRENT_TIMESTAMP)
        """);
  }

  @Test
  @DisplayName("REVISADO: devuelve solo pedidos revisados con observación y fecha de revisión")
  void listaSoloRevisadosConTrazabilidad() {
    // Ejecutar (Act)
    List<PedidoRevisionEstado> revisados = repository.listarPorRevisado(true);

    // Verificar (Assert)
    assertEquals(1, revisados.size());
    PedidoRevisionEstado pedido = revisados.get(0);
    assertEquals(1L, pedido.id());
    assertTrue(pedido.revisado());
    assertEquals("Stock verificado", pedido.observacion());
    assertNotNull(pedido.fechaRevision());
  }

  @Test
  @DisplayName("PENDIENTE: devuelve pedidos sin revisión y sin observación")
  void listaPendientesSinObservacion() {
    // Ejecutar (Act)
    List<PedidoRevisionEstado> pendientes = repository.listarPorRevisado(false);

    // Verificar (Assert)
    assertEquals(List.of(3L, 2L), pendientes.stream().map(PedidoRevisionEstado::id).toList());
    assertFalse(pendientes.get(0).revisado());
    assertNull(pendientes.get(0).observacion());
    assertNull(pendientes.get(0).fechaRevision());
  }

  @Test
  @DisplayName("Conteo: una sola consulta agregada devuelve total y revisados")
  void cuentaTotalYRevisados() {
    // Ejecutar (Act)
    ConteoRevisionProjection conteo = repository.contarRevisiones();

    // Verificar (Assert)
    assertEquals(3, conteo.totalPedidos());
    assertEquals(1, conteo.totalRevisados());
  }
}
