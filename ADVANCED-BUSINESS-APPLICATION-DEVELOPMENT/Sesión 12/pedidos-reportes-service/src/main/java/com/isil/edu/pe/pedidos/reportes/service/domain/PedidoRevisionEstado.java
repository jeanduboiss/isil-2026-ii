package com.isil.edu.pe.pedidos.reportes.service.domain;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PA4: pedido con su estado de revisión. observacion y fechaRevision
 * solo tienen valor cuando el pedido está revisado.
 */
public record PedidoRevisionEstado(
    Long id,
    String cliente,
    String productoCodigo,
    String productoNombre,
    int cantidad,
    BigDecimal total,
    LocalDateTime fecha,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) { }
