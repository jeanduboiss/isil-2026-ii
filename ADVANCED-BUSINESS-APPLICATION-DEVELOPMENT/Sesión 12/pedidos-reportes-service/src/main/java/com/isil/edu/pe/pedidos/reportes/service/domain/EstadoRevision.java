package com.isil.edu.pe.pedidos.reportes.service.domain;

import com.isil.edu.pe.pedidos.reportes.exception.ParametroInvalidoException;

/**
 * PA4: estados válidos para el filtro ?estado= de /revisiones.
 */
public enum EstadoRevision {
  PENDIENTE,
  REVISADO;

  /**
   * Convierte el texto recibido. Vacío o null significa "sin filtro".
   *
   * @throws ParametroInvalidoException si el valor no es PENDIENTE ni REVISADO
   */
  public static EstadoRevision desde(String valor) {
    if (valor == null || valor.isBlank()) {
      return null;
    }
    try {
      return EstadoRevision.valueOf(valor.trim().toUpperCase());
    } catch (IllegalArgumentException e) {
      throw new ParametroInvalidoException(
          "El parámetro estado debe ser PENDIENTE o REVISADO. Valor recibido: " + valor.trim());
    }
  }
}
