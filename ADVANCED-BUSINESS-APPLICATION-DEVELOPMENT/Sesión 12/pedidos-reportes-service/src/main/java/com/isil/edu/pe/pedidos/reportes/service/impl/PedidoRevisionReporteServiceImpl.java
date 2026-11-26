package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.repository.PedidoRevisionReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.repository.projection.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.service.PedidoRevisionReporteService;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadisticasRevision;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadoRevision;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * PA4: reglas de las consultas de revisión. Los cálculos del resumen se
 * hacen aquí y no en el controlador.
 */
@Service
public class PedidoRevisionReporteServiceImpl implements PedidoRevisionReporteService {

  private static final BigDecimal CIEN = BigDecimal.valueOf(100);

  private final PedidoRevisionReporteJdbcRepository repository;

  public PedidoRevisionReporteServiceImpl(PedidoRevisionReporteJdbcRepository repository) {
    this.repository = repository;
  }

  @Override
  public List<PedidoRevisionEstado> listarRevisiones(String estado) {
    EstadoRevision filtro = EstadoRevision.desde(estado);
    if (filtro == null) {
      return repository.listarTodos();
    }
    return repository.listarPorRevisado(filtro == EstadoRevision.REVISADO);
  }

  @Override
  public EstadisticasRevision obtenerEstadisticas() {
    ConteoRevisionProjection conteo = repository.contarRevisiones();
    long total = conteo.totalPedidos();
    long revisados = conteo.totalRevisados();
    long pendientes = total - revisados;

    // Sin pedidos el porcentaje es 0, así se evita dividir entre cero
    BigDecimal porcentaje = total == 0
        ? BigDecimal.ZERO.setScale(2)
        : BigDecimal.valueOf(revisados).multiply(CIEN)
            .divide(BigDecimal.valueOf(total), 2, RoundingMode.HALF_UP);

    return new EstadisticasRevision(total, revisados, pendientes, porcentaje);
  }
}
