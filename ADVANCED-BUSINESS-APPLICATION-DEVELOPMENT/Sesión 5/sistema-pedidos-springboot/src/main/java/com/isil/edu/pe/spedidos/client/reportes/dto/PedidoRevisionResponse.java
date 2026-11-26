package com.isil.edu.pe.spedidos.client.reportes.dto;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PA4: DTO de transporte de GET /api/v1/pedidos/revisiones.
 * No es la entidad JPA Pedido; solo copia el contrato JSON del servicio.
 */
public record PedidoRevisionResponse(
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
