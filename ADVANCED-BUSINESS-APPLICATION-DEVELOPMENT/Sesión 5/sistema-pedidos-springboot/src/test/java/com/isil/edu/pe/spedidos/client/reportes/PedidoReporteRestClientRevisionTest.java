package com.isil.edu.pe.spedidos.client.reportes;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import java.math.BigDecimal;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.RestClient;

/**
 * PA4: contrato del cliente HTTP y manejo de indisponibilidad de
 * pedidos-reportes-service, sin levantar el servicio real.
 */
class PedidoReporteRestClientRevisionTest {

  private static final String BASE_URL = "http://reportes.test/pedidos-reportes-service/api/v1/pedidos";

  private MockRestServiceServer servidor;
  private PedidoReporteRestClient client;

  @BeforeEach
  void setUp() {
    RestClient.Builder builder = RestClient.builder();
    servidor = MockRestServiceServer.bindTo(builder).build();
    client = new PedidoReporteRestClient(builder.build(), BASE_URL);
  }

  @Test
  @DisplayName("Contrato: convierte el JSON de /revisiones en DTO de transporte")
  void convierteJsonDeRevisionesEnDto() {
    // Preparar (Arrange)
    String json = """
        [
          {"id": 7, "cliente": "Ana Torres", "productoCodigo": "LAP-001", "productoNombre": "Laptop",
           "cantidad": 1, "total": 2500.00, "fecha": "2026-11-26T10:15:00", "revisado": true,
           "observacion": "Stock verificado", "fechaRevision": "2026-11-26T11:00:00"},
          {"id": 6, "cliente": "Luis Quispe", "productoCodigo": "TEC-001", "productoNombre": "Teclado",
           "cantidad": 1, "total": 120.00, "fecha": "2026-11-26T09:00:00", "revisado": false}
        ]
        """;
    servidor.expect(requestTo(BASE_URL + "/revisiones"))
        .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

    // Ejecutar (Act)
    List<PedidoRevisionResponse> pedidos = client.listarRevisiones("");

    // Verificar (Assert)
    servidor.verify();
    assertEquals(2, pedidos.size());
    assertTrue(pedidos.get(0).revisado());
    assertEquals("Stock verificado", pedidos.get(0).observacion());
    assertFalse(pedidos.get(1).revisado());
    assertNull(pedidos.get(1).fechaRevision());
  }

  @Test
  @DisplayName("Contrato: envía el filtro estado y lee el resumen de /estadisticas/revisiones")
  void enviaFiltroEstadoYLeeEstadisticas() {
    // Preparar (Arrange)
    servidor.expect(requestTo(BASE_URL + "/revisiones?estado=REVISADO"))
        .andRespond(withSuccess("[]", MediaType.APPLICATION_JSON));
    servidor.expect(requestTo(BASE_URL + "/estadisticas/revisiones"))
        .andRespond(withSuccess("""
            {"totalPedidos": 4, "totalRevisados": 1, "totalPendientes": 3, "porcentajeRevisado": 25.00}
            """, MediaType.APPLICATION_JSON));

    // Ejecutar (Act)
    List<PedidoRevisionResponse> revisados = client.listarRevisiones("REVISADO");
    EstadisticasRevisionResponse estadisticas = client.obtenerEstadisticasRevision();

    // Verificar (Assert)
    servidor.verify();
    assertTrue(revisados.isEmpty());
    assertEquals(4, estadisticas.totalPedidos());
    assertEquals(3, estadisticas.totalPendientes());
    assertEquals(0, new BigDecimal("25.00").compareTo(estadisticas.porcentajeRevisado()));
  }

  @Test
  @DisplayName("Indisponibilidad: un 503 del servicio se traduce a PedidoReporteNoDisponibleException")
  void traduceError503AExcepcionControlada() {
    // Preparar (Arrange)
    servidor.expect(requestTo(BASE_URL + "/estadisticas/revisiones"))
        .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

    // Ejecutar (Act)
    PedidoReporteNoDisponibleException error = assertThrows(PedidoReporteNoDisponibleException.class,
        () -> client.obtenerEstadisticasRevision());

    // Verificar (Assert)
    assertTrue(error.getMessage().contains("puerto 8083"));
  }

  @Test
  @DisplayName("Parámetro inválido: un 400 del servicio se traduce a PedidoReporteSolicitudException")
  void traduceError400AExcepcionDeSolicitud() {
    // Preparar (Arrange)
    servidor.expect(requestTo(BASE_URL + "/revisiones?estado=OTRO"))
        .andRespond(withStatus(HttpStatus.BAD_REQUEST));

    // Ejecutar (Act)
    PedidoReporteSolicitudException error = assertThrows(PedidoReporteSolicitudException.class,
        () -> client.listarRevisiones("OTRO"));

    // Verificar (Assert)
    assertEquals(400, error.getStatus());
  }

  @Test
  @DisplayName("Indisponibilidad: sin conexión al puerto del servicio se responde de forma controlada")
  void traduceConexionRechazadaAExcepcionControlada() {
    // Preparar (Arrange): puerto 1 de localhost, donde no escucha ningún servicio
    SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
    factory.setConnectTimeout(Duration.ofMillis(500));
    RestClient restClient = RestClient.builder().requestFactory(factory).build();
    PedidoReporteRestClient clientSinServicio =
        new PedidoReporteRestClient(restClient, "http://localhost:1/pedidos-reportes-service/api/v1/pedidos");

    // Ejecutar y verificar (Act + Assert)
    assertThrows(PedidoReporteNoDisponibleException.class, () -> clientSinServicio.listarRevisiones(""));
  }
}
