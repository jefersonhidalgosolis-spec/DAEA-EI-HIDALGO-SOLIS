package com.isil.pe.service.impl;
 
import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import com.isil.pe.exception.PedidoConflictoException;
import com.isil.pe.exception.PedidoException;
import com.isil.pe.exception.PedidoNoEncontradoException;
import com.isil.pe.repository.PedidoRevisionJdbcRepository;
import com.isil.pe.service.PedidoRevisionService; 
import java.util.List;
import java.util.Locale; 
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Implementación transaccional de {@link PedidoRevisionService} usando Spring JDBC.
 *
 * <p>La transacción es estrictamente local a la base de datos de pedidos;
 * no realiza llamadas HTTP a servicios externos dentro del bloque transaccional.</p>
 */
@Service
public class PedidoRevisionServiceImpl implements PedidoRevisionService {

  private final PedidoRevisionJdbcRepository pedidoRevisionJdbcRepository;

  public PedidoRevisionServiceImpl(
      PedidoRevisionJdbcRepository pedidoRevisionJdbcRepository) {
    this.pedidoRevisionJdbcRepository = pedidoRevisionJdbcRepository;
  }

  @Override
  @Transactional
  public PedidoRevisionDetalleDto revisarPedido(Long pedidoId, String observacion) {
    validarParametros(pedidoId, observacion);

    Boolean estadoActual = pedidoRevisionJdbcRepository.obtenerEstadoRevisado(pedidoId);
    if (estadoActual == null) {
      throw new PedidoNoEncontradoException("No existe un pedido con el ID " + pedidoId + ".");
    }

    if (Boolean.TRUE.equals(estadoActual)) {
      throw new PedidoConflictoException("El pedido #" + pedidoId + " ya fue revisado anteriormente.");
    }

    int filasActualizadas = pedidoRevisionJdbcRepository.marcarPedidoComoRevisado(pedidoId);
    if (filasActualizadas != 1) {
      throw new PedidoConflictoException("No se pudo actualizar el estado del pedido #" + pedidoId + ".");
    }

    try {
      int filasInsertadas = pedidoRevisionJdbcRepository.registrarRevision(
          pedidoId, observacion.trim());
      if (filasInsertadas != 1) {
        throw new PedidoException(
            "No se pudo registrar la trazabilidad de revisión para el pedido #" + pedidoId + ".");
      }
    } catch (DuplicateKeyException ex) {
      throw new PedidoConflictoException(
          "El pedido #" + pedidoId + " ya cuenta con una revisión registrada.", ex);
    }

    return new PedidoRevisionDetalleDto(
        pedidoId,
        null,
        null,
        null,
        true,
        observacion,
        null
    ); 
  }

  @Override
  @Transactional(readOnly = true)
  public List<PedidoRevisionDetalleDto> listarRevisiones(String estado) {
    Boolean revisadoFiltro = parsearEstado(estado);
    return pedidoRevisionJdbcRepository.listarRevisionesPorEstado(revisadoFiltro);
  }

  private void validarParametros(Long pedidoId, String observacion) {
    if (pedidoId == null || pedidoId <= 0) {
      throw new PedidoException("El identificador del pedido debe ser mayor que cero.");
    }

    if (observacion == null || observacion.isBlank()) {
      throw new PedidoException("La observación de revisión es obligatoria.");
    }
  }

  private Boolean parsearEstado(String estado) {
    if (estado == null || estado.isBlank()) {
      return null;
    }

    return switch (estado.trim().toUpperCase(Locale.ROOT)) {
      case "PENDIENTE" -> Boolean.FALSE;
      case "REVISADO" -> Boolean.TRUE;
      default -> throw new PedidoException(
          "Estado de revisión inválido: " + estado + ". Use PENDIENTE o REVISADO.");
    };
  }
}

