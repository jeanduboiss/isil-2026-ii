package com.isil.edu.pe.spedidos.repository;

import java.time.LocalDateTime;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.jdbc.support.GeneratedKeyHolder;
import org.springframework.jdbc.support.KeyHolder;
import org.springframework.stereotype.Repository;

/**
 * PA4: escrituras JDBC de la revisión de pedidos.
 *
 * <p>Todas las sentencias usan parámetros con nombre; los valores que envía
 * el usuario nunca se concatenan dentro del SQL. Este repositorio no abre ni
 * confirma transacciones: eso lo decide PedidoRevisionServiceImpl.</p>
 */
@Repository
public class PedidoRevisionJdbcRepository {

  private final NamedParameterJdbcTemplate jdbcTemplate;

  public PedidoRevisionJdbcRepository(NamedParameterJdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Escritura 1: marca el pedido como revisado solo si todavía está pendiente.
   *
   * @return 1 si se actualizó; 0 si el pedido no existe o ya estaba revisado
   */
  public int marcarComoRevisado(long pedidoId) {
    String sql = """
        UPDATE pedido
        SET revisado = TRUE
        WHERE id = :pedidoId
          AND revisado = FALSE
        """;
    return jdbcTemplate.update(sql, new MapSqlParameterSource("pedidoId", pedidoId));
  }

  /**
   * Escritura 2: registra la trazabilidad de la revisión.
   *
   * @return id generado para la fila de pedido_revision
   */
  public long insertarRevision(long pedidoId, String observacion, LocalDateTime fechaRevision) {
    String sql = """
        INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
        VALUES (:pedidoId, :observacion, :fechaRevision)
        """;
    MapSqlParameterSource parametros = new MapSqlParameterSource()
        .addValue("pedidoId", pedidoId)
        .addValue("observacion", observacion)
        .addValue("fechaRevision", fechaRevision);

    KeyHolder keyHolder = new GeneratedKeyHolder();
    jdbcTemplate.update(sql, parametros, keyHolder, new String[] {"id"});
    Number id = keyHolder.getKey();
    return id == null ? 0L : id.longValue();
  }

  /**
   * Consulta de apoyo para distinguir "no existe" de "ya revisado".
   */
  public boolean existePedido(long pedidoId) {
    String sql = "SELECT COUNT(*) FROM pedido WHERE id = :pedidoId";
    Integer total = jdbcTemplate.queryForObject(sql,
        new MapSqlParameterSource("pedidoId", pedidoId), Integer.class);
    return total != null && total > 0;
  }
}
