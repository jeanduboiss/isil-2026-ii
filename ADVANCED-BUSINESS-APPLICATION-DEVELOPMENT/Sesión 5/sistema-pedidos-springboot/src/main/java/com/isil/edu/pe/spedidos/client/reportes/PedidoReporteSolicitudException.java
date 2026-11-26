package com.isil.edu.pe.spedidos.client.reportes;

/**
 * PA4: pedidos-reportes-service rechazó la solicitud con un código 4xx
 * (por ejemplo, un estado de revisión inválido).
 */
public class PedidoReporteSolicitudException extends RuntimeException {

  private final int status;

  public PedidoReporteSolicitudException(String message, int status, Throwable cause) {
    super(message, cause);
    this.status = status;
  }

  public int getStatus() {
    return status;
  }
}
