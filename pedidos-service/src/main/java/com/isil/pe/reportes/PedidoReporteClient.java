package com.isil.pe.reportes;

import com.isil.pe.reportes.dto.EstadisticasRevisionResponse;
import com.isil.pe.reportes.dto.PedidoReporteResponse;
import com.isil.pe.reportes.dto.PedidoRevisionResponse;
import com.isil.pe.reportes.dto.ProductoVendidoResponse;
import com.isil.pe.reportes.dto.ResumenPedidosResponse;
import java.util.List;

public interface PedidoReporteClient {

  ResumenPedidosResponse obtenerResumen();

  List<PedidoReporteResponse> buscarPorCliente(String cliente);

  List<ProductoVendidoResponse> listarProductosMasVendidos();

  List<PedidoRevisionResponse > listarPorEstado(String estado);
   
  EstadisticasRevisionResponse obtenerEstadisticas(); 

}
