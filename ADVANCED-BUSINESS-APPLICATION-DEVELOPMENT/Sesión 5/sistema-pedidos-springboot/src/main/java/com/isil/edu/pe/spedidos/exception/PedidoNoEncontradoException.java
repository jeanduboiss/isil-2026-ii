package com.isil.edu.pe.spedidos.exception;

/**
 * PA4: el pedido que se quiere revisar no existe (HTTP 404).
 */
public class PedidoNoEncontradoException extends PedidoException {

  public PedidoNoEncontradoException(long pedidoId) {
    super("No existe el pedido con ID " + pedidoId + ".");
  }
}
