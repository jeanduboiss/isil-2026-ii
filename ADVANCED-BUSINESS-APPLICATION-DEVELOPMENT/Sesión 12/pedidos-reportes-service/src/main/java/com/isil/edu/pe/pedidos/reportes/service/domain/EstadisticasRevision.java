package com.isil.edu.pe.pedidos.reportes.service.domain;

import java.math.BigDecimal;

/**
 * PA4: indicadores de avance de la revisión de pedidos.
 */
public record EstadisticasRevision(
    long totalPedidos,
    long totalRevisados,
    long totalPendientes,
    BigDecimal porcentajeRevisado
) { }
