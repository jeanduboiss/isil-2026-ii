package com.isil.edu.pe.spedidos.exception;

/**
 * PA4: los datos de la revisión no cumplen las validaciones (HTTP 400).
 */
public class RevisionInvalidaException extends PedidoException {

  public RevisionInvalidaException(String message) {
    super(message);
  }
}
