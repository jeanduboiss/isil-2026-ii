package com.isil.edu.pe.pedidos.reportes.service;

import com.isil.edu.pe.pedidos.reportes.service.domain.EstadisticasRevision;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.util.List;

/**
 * PA4: consultas del módulo de revisión de pedidos.
 */
public interface PedidoRevisionReporteService {

  List<PedidoRevisionEstado> listarRevisiones(String estado);

  EstadisticasRevision obtenerEstadisticas();
}
