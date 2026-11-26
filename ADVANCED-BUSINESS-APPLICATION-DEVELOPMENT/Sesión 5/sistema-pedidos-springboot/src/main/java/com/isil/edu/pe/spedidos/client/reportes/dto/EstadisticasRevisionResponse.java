package com.isil.edu.pe.spedidos.client.reportes.dto;

import java.math.BigDecimal;

/**
 * PA4: DTO de transporte de GET /api/v1/pedidos/estadisticas/revisiones.
 */
public record EstadisticasRevisionResponse(
    long totalPedidos,
    long totalRevisados,
    long totalPendientes,
    BigDecimal porcentajeRevisado
) { }
