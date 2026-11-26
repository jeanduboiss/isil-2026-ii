package com.isil.edu.pe.pedidos.reportes.controller.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * PA4: representación JSON de un pedido y su revisión.
 * En pedidos pendientes no se envían observacion ni fechaRevision.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record PedidoRevisionDto(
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
) {

  public static PedidoRevisionDto from(PedidoRevisionEstado pedido) {
    return new PedidoRevisionDto(
        pedido.id(),
        pedido.cliente(),
        pedido.productoCodigo(),
        pedido.productoNombre(),
        pedido.cantidad(),
        pedido.total(),
        pedido.fecha(),
        pedido.revisado(),
        pedido.observacion(),
        pedido.fechaRevision());
  }
}
