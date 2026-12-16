package com.isil.pe.repository; 
 
import java.util.Map; 
import java.util.List;
import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import java.sql.Timestamp; 
import org.springframework.jdbc.core.namedparam.MapSqlParameterSource; 
import org.springframework.jdbc.core.namedparam.NamedParameterJdbcTemplate;
import org.springframework.stereotype.Repository;

@Repository
public class PedidoRevisionJdbcRepository {

  private final NamedParameterJdbcTemplate namedParameterJdbcTemplate;

  public PedidoRevisionJdbcRepository(
      NamedParameterJdbcTemplate namedParameterJdbcTemplate) {
    this.namedParameterJdbcTemplate = namedParameterJdbcTemplate;
  }

  /**
   * Verifica si el pedido existe y devuelve su estado actual de 'revisado'.
   * Retorna null si el pedido no existe.
   */
  public Boolean obtenerEstadoRevisado(Long pedidoId) {
    String sql = """
        SELECT revisado
        FROM pedido
        WHERE id = :pedidoId
        """;

    List<Boolean> rows = namedParameterJdbcTemplate.queryForList(
        sql,
        Map.of("pedidoId", pedidoId),
        Boolean.class
    );

    return rows.isEmpty() ? null : rows.get(0);
  }

  /**
   * Marca el pedido como revisado (revisado = true).
   * Retorna la cantidad de filas afectadas. ---se cambio 
   */
  public int marcarPedidoComoRevisado(Long pedidoId) {
    String sql = """
        UPDATE pedido
        SET revisado = :nuevoEstado
        WHERE id = :pedidoId
          AND (revisado = :estadoPendiente OR revisado IS NULL)
        """;

    MapSqlParameterSource params = new MapSqlParameterSource() 
        .addValue("nuevoEstado", Boolean.TRUE)
        .addValue("estadoPendiente", Boolean.FALSE)
        .addValue("pedidoId", pedidoId);

    return namedParameterJdbcTemplate.update(sql, params);
  }

  /**
   * Registra la evidencia de revisión en pedido_revision.
   * Retorna la cantidad de filas insertadas.
   */
  public int registrarRevision(Long pedidoId, String observacion) {
    String sql = """
        INSERT INTO pedido_revision (pedido_id, observacion, fecha_revision)
        VALUES (:pedidoId, :observacion, CURRENT_TIMESTAMP(6))
        """;

    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue("pedidoId", pedidoId)
        .addValue("observacion", observacion.trim());

    return namedParameterJdbcTemplate.update(sql, params);
  }

  /** ei
   * Lista pedidos con su detalle de revisión.
   * Si revisadoFiltro es null, devuelve todos; si es true/false, filtra por estado.
   */
  public List<PedidoRevisionDetalleDto> listarRevisionesPorEstado(Boolean revisadoFiltro) {
    String sql = """
        SELECT p.id AS pedido_id,
               p.cliente,
               p.producto_codigo,
               p.total,
               p.revisado,
               pr.observacion,
               pr.fecha_revision
        FROM pedido p
        LEFT JOIN pedido_revision pr ON pr.pedido_id = p.id
        WHERE (:revisadoFiltro IS NULL OR p.revisado = :revisadoFiltro)
        ORDER BY p.id DESC
        """;

    MapSqlParameterSource params = new MapSqlParameterSource()
        .addValue("revisadoFiltro", revisadoFiltro);

    return namedParameterJdbcTemplate.query(sql, params, (rs, rowNum) -> {
      Timestamp fechaTs = rs.getTimestamp("fecha_revision");
      return new PedidoRevisionDetalleDto(
          rs.getLong("pedido_id"),
          rs.getString("cliente"),
          rs.getString("producto_codigo"),
          rs.getBigDecimal("total"),
          rs.getBoolean("revisado"),
          rs.getString("observacion"),
          fechaTs != null ? fechaTs.toLocalDateTime() : null
      );
    });
  }
}