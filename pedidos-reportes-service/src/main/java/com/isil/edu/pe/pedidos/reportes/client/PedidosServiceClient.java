package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import java.util.List;

public interface PedidosServiceClient {

  List<PedidoRevisionEstado> obtenerRevisiones(String estado);
}