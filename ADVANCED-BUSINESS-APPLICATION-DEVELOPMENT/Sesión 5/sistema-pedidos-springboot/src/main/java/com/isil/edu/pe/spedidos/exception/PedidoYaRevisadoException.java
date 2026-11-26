package com.isil.edu.pe.spedidos.exception;

/**
 * PA4: el pedido ya tiene una revisión confirmada (HTTP 409).
 */
public class PedidoYaRevisadoException extends PedidoException {

  public PedidoYaRevisadoException(long pedidoId) {
    super("El pedido " + pedidoId + " ya fue revisado. No se registra una segunda revisión.");
  }
}
