package com.isil.edu.pe.pedidos.reportes.service.impl;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.isil.edu.pe.pedidos.reportes.exception.ParametroInvalidoException;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.repository.projection.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadisticasRevision;
import java.math.BigDecimal;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

/**
 * PA4: reglas del servicio de revisión aisladas con Mockito.
 */
@ExtendWith(MockitoExtension.class)
class PedidoRevisionReporteServiceImplTest {

  @Mock
  private PedidoRevisionReporteJdbcRepository repository;

  @InjectMocks
  private PedidoRevisionReporteServiceImpl service;

  @Test
  @DisplayName("Estadísticas: calcula pendientes y porcentaje con dos decimales")
  void calculaPendientesYPorcentaje() {
    // Preparar (Arrange)
    when(repository.contarRevisiones()).thenReturn(new ConteoRevisionProjection(3, 2));

    // Ejecutar (Act)
    EstadisticasRevision estadisticas = service.obtenerEstadisticas();

    // Verificar (Assert)
    assertEquals(3, estadisticas.totalPedidos());
    assertEquals(2, estadisticas.totalRevisados());
    assertEquals(1, estadisticas.totalPendientes());
    assertEquals(new BigDecimal("66.67"), estadisticas.porcentajeRevisado());
  }

  @Test
  @DisplayName("Estadísticas: sin pedidos el porcentaje es 0.00 y no divide entre cero")
  void devuelveCeroPorcientoSinPedidos() {
    // Preparar (Arrange)
    when(repository.contarRevisiones()).thenReturn(new ConteoRevisionProjection(0, 0));

    // Ejecutar (Act)
    EstadisticasRevision estadisticas = service.obtenerEstadisticas();

    // Verificar (Assert)
    assertEquals(new BigDecimal("0.00"), estadisticas.porcentajeRevisado());
    assertEquals(0, estadisticas.totalPendientes());
  }

  @Test
  @DisplayName("Filtro: estado en minúsculas se acepta y consulta revisado = false")
  void aceptaEstadoEnMinusculas() {
    // Preparar (Arrange)
    when(repository.listarPorRevisado(false)).thenReturn(List.of());

    // Ejecutar (Act)
    service.listarRevisiones(" pendiente ");

    // Verificar (Assert)
    verify(repository).listarPorRevisado(false);
  }

  @Test
  @DisplayName("Filtro: un estado desconocido se rechaza antes de consultar la base")
  void rechazaEstadoDesconocidoAntesDeConsultar() {
    // Ejecutar (Act)
    ParametroInvalidoException error = assertThrows(ParametroInvalidoException.class,
        () -> service.listarRevisiones("ANULADO"));

    // Verificar (Assert)
    assertEquals("El parámetro estado debe ser PENDIENTE o REVISADO. Valor recibido: ANULADO",
        error.getMessage());
    verifyNoInteractions(repository);
  }
}
