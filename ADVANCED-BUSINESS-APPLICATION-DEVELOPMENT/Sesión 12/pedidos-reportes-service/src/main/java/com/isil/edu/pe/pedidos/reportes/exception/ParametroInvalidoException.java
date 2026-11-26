package com.isil.edu.pe.pedidos.reportes.exception;

/**
 * PA4: un parámetro de consulta no tiene un valor permitido (HTTP 400).
 */
public class ParametroInvalidoException extends RuntimeException {

  public ParametroInvalidoException(String message) {
    super(message);
  }
}
