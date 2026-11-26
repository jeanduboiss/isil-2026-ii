package com.isil.edu.pe.spedidos.service;

import com.isil.edu.pe.spedidos.repository.model.PedidoRevision;

/**
 * PA4: operación de revisión de pedidos.
 */
public interface PedidoRevisionService {

  /**
   * Marca el pedido como revisado y registra su trazabilidad en una sola
   * transacción local.
   *
   * @throws com.isil.edu.pe.spedidos.exception.RevisionInvalidaException datos inválidos
   * @throws com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException el pedido no existe
   * @throws com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException ya tiene revisión
   */
  PedidoRevision revisar(long pedidoId, String observacion);
}
