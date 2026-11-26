package com.isil.edu.pe.spedidos.repository.model;

import java.time.LocalDateTime;

/**
 * Fila registrada en la tabla pedido_revision.
 */
public record PedidoRevision(
    Long id,
    Long pedidoId,
    String observacion,
    LocalDateTime fechaRevision
) { }
