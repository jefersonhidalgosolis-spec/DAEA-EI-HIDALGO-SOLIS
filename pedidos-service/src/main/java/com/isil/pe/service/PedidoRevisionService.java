package com.isil.pe.service;

import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import java.util.List;

public interface PedidoRevisionService {

  /**
   * Marca un pedido existente y pendiente como revisado y registra su trazabilidad
   * dentro de una única transacción local.
   *
   * @param pedidoId identificador del pedido
   * @param observacion observación registrada durante la revisión
   */
  PedidoRevisionDetalleDto revisarPedido(Long pedidoId, String observacion);

  List<PedidoRevisionDetalleDto> listarRevisiones(String estado);
}

