package com.isil.edu.pe.spedidos.client.reportes;

import com.isil.edu.pe.spedidos.client.reportes.dto.EstadisticasRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoReporteResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.PedidoRevisionResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ProductoVendidoResponse;
import com.isil.edu.pe.spedidos.client.reportes.dto.ResumenPedidosResponse;
import java.util.List;

public interface PedidoReporteClient {

  ResumenPedidosResponse obtenerResumen();

  List<PedidoReporteResponse> buscarPorCliente(String cliente);

  List<ProductoVendidoResponse> listarProductosMasVendidos();

  /**
   * PA4: consume GET /revisiones?estado=PENDIENTE|REVISADO.
   * Si estado viene vacío, el servicio devuelve todos los pedidos.
   */
  List<PedidoRevisionResponse> listarRevisiones(String estado);

  /**
   * PA4: consume GET /estadisticas/revisiones.
   */
  EstadisticasRevisionResponse obtenerEstadisticasRevision();

}
