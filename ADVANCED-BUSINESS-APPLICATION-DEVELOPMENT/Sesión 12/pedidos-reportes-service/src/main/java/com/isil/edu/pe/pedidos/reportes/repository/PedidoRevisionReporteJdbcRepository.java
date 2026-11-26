package com.isil.edu.pe.pedidos.reportes.repository;

import com.isil.edu.pe.pedidos.reportes.repository.projection.ConteoRevisionProjection;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource;
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

/**
 * PA4: consultas de solo lectura sobre pedido y pedido_revision.
 */
@Repository
public class PedidoRevisionReporteJdbcRepository {

  private static final String SELECT_REVISIONES = """
      SELECT p.id,
             p.cliente,
             p.producto_codigo,
             p.producto_nombre,
             p.cantidad,
             p.total,
             p.fecha,
             p.revisado,
             r.observacion,
             r.fecha_revision
      FROM pedido p
      LEFT JOIN pedido_revision r ON r.pedido_id = p.id
      """;

  private final NamedParameterJdbcTemplate jdbcTemplate;

  public PedidoRevisionReporteJdbcRepository(NamedParameterJdbcTemplate jdbcTemplate) {
    this.jdbcTemplate = jdbcTemplate;
  }

  /**
   * Lista todos los pedidos con su estado de revisión.
   */
  public List<PedidoRevisionEstado> listarTodos() {
    String sql = SELECT_REVISIONES + " ORDER BY p.id DESC";
    return jdbcTemplate.query(sql, this::mapear);
  }

  /**
   * Lista los pedidos filtrados por el valor de pedido.revisado.
   */
  public List<PedidoRevisionEstado> listarPorRevisado(boolean revisado) {
    String sql = SELECT_REVISIONES + " WHERE p.revisado = :revisado ORDER BY p.id DESC";
    return jdbcTemplate.query(sql, new MapSqlParameterSource("revisado", revisado), this::mapear);
  }

  /**
   * Cuenta el total de pedidos y cuántos están revisados.
   */
  public ConteoRevisionProjection contarRevisiones() {
    String sql = """
        SELECT COUNT(*) AS total_pedidos,
               COALESCE(SUM(CASE WHEN revisado = TRUE THEN 1 ELSE 0 END), 0) AS total_revisados
        FROM pedido
        """;
    return jdbcTemplate.queryForObject(sql, new MapSqlParameterSource(),
        (rs, rowNum) -> new ConteoRevisionProjection(
            rs.getLong("total_pedidos"),
            rs.getLong("total_revisados")));
  }

  private PedidoRevisionEstado mapear(ResultSet rs, int rowNum) throws SQLException {
    return new PedidoRevisionEstado(
        rs.getLong("id"),
        rs.getString("cliente"),
        rs.getString("producto_codigo"),
        rs.getString("producto_nombre"),
        rs.getInt("cantidad"),
        rs.getBigDecimal("total"),
        aFecha(rs.getTimestamp("fecha")),
        rs.getBoolean("revisado"),
        rs.getString("observacion"),
        aFecha(rs.getTimestamp("fecha_revision")));
  }

  private LocalDateTime aFecha(Timestamp valor) {
    return valor == null ? null : valor.toLocalDateTime();
  }
}
