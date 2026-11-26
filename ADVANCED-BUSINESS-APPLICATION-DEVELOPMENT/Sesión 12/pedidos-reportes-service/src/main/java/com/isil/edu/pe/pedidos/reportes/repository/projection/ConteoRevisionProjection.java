package com.isil.edu.pe.pedidos.reportes.repository.projection;

/**
 * PA4: conteo obtenido con una sola consulta agregada.
 */
public record ConteoRevisionProjection(
    long totalPedidos,
    long totalRevisados
) { }
