package com.isil.edu.pe.spedidos.service.impl;

import com.isil.edu.pe.spedidos.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.spedidos.exception.PedidoYaRevisadoException;
import com.isil.edu.pe.spedidos.exception.RevisionInvalidaException;
import com.isil.edu.pe.spedidos.repository.PedidoRevisionJdbcRepository;
import com.isil.edu.pe.spedidos.repository.model.PedidoRevision;
import com.isil.edu.pe.spedidos.service.PedidoRevisionService;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * PA4: revisión de pedidos con transacción local de Spring JDBC.
 *
 * <pre>
 * Transacción local en MySQL (anotación Transactional)
 *   1. UPDATE pedido SET revisado = TRUE ...
 *   2. INSERT INTO pedido_revision ...
 * commit si ambas terminan bien; rollback ante cualquier RuntimeException
 * </pre>
 *
 * <p>Dentro de este método no hay llamadas HTTP a inventario-service ni a
 * pedidos-reportes-service, así la transacción solo depende de MySQL.</p>
 */
@Service
public class PedidoRevisionServiceImpl implements PedidoRevisionService {

  static final int MAX_OBSERVACION = 250;

  private final PedidoRevisionJdbcRepository revisionRepository;

  public PedidoRevisionServiceImpl(PedidoRevisionJdbcRepository revisionRepository) {
    this.revisionRepository = revisionRepository;
  }

  @Override
  @Transactional
  public PedidoRevision revisar(long pedidoId, String observacion) {
    // Las validaciones van antes de cualquier escritura
    String texto = validar(pedidoId, observacion);

    int filas = revisionRepository.marcarComoRevisado(pedidoId);
    if (filas == 0) {
      if (!revisionRepository.existePedido(pedidoId)) {
        throw new PedidoNoEncontradoException(pedidoId);
      }
      throw new PedidoYaRevisadoException(pedidoId);
    }

    // Si este INSERT falla, Spring revierte también el UPDATE anterior
    LocalDateTime fechaRevision = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
    try {
      long revisionId = revisionRepository.insertarRevision(pedidoId, texto, fechaRevision);
      return new PedidoRevision(revisionId, pedidoId, texto, fechaRevision);
    } catch (DuplicateKeyException e) {
      // uk_pedido_revision_pedido: ya existe una revisión para este pedido
      throw new PedidoYaRevisadoException(pedidoId);
    }
  }

  private String validar(long pedidoId, String observacion) {
    if (pedidoId <= 0) {
      throw new RevisionInvalidaException("El ID del pedido debe ser mayor que cero.");
    }
    if (observacion == null || observacion.isBlank()) {
      throw new RevisionInvalidaException("La observación de la revisión es obligatoria.");
    }
    String texto = observacion.trim();
    if (texto.length() > MAX_OBSERVACION) {
      throw new RevisionInvalidaException(
          "La observación no debe superar " + MAX_OBSERVACION + " caracteres.");
    }
    return texto;
  }
}
