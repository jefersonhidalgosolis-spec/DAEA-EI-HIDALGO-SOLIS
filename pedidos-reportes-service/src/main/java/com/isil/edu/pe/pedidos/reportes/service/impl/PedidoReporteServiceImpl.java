package com.isil.edu.pe.pedidos.reportes.service.impl;

import com.isil.edu.pe.pedidos.reportes.client.PedidosServiceClient;
import com.isil.edu.pe.pedidos.reportes.exception.PedidoNoEncontradoException;
import com.isil.edu.pe.pedidos.reportes.repository.PedidoReporteJdbcRepository;
import com.isil.edu.pe.pedidos.reportes.repository.projection.ResumenPedidosProjection;
import com.isil.edu.pe.pedidos.reportes.service.PedidoReporteService;
import com.isil.edu.pe.pedidos.reportes.service.domain.EstadisticasRevision;
import com.isil.edu.pe.pedidos.reportes.service.domain.Pedido;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado;
import com.isil.edu.pe.pedidos.reportes.service.domain.ProductoVendido;
import com.isil.edu.pe.pedidos.reportes.service.domain.ResumenPedidos;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Locale;
import org.springframework.stereotype.Service;

/**
 * Implementación del servicio de reporte de pedidos.
 */
@Service
public class PedidoReporteServiceImpl implements PedidoReporteService {

  private final PedidoReporteJdbcRepository jdbcRepository;
  private final PedidosServiceClient pedidosServiceClient;

  public PedidoReporteServiceImpl(PedidoReporteJdbcRepository jdbcRepository,
      PedidosServiceClient pedidosServiceClient) {
      this.jdbcRepository = jdbcRepository;
      this.pedidosServiceClient = pedidosServiceClient;
  }

  @Override
  public Pedido obtenerPorId(long id) {
    return jdbcRepository.buscarPorId(id).orElseThrow(() -> new PedidoNoEncontradoException(id));
  }

  @Override
  public List<Pedido> listarTodos() {
    return jdbcRepository.listarTodos();
  }

  @Override
  public ResumenPedidos obtenerResumen() {
    ResumenPedidosProjection resumenPedidos = jdbcRepository.obtenerResumen();
    return new ResumenPedidos(resumenPedidos.totalPedidos(), resumenPedidos.totalUnidades(),
        resumenPedidos.importeAcumulado(), resumenPedidos.ticketPromedio());
  }

  @Override
  public List<Pedido> buscarPorCliente(String cliente) {
    if (cliente == null || cliente.isBlank()) {
      return List.of();
    }

    return jdbcRepository.buscarPorCliente(cliente);
  }

  @Override
  public List<ProductoVendido> listarProductosMasVendidos() {
    return jdbcRepository.listarProductosMasVendidos()
        .stream()
        .map(item ->
            new ProductoVendido(
                item.productoCodigo(),
                item.productoNombre(),
                item.totalPedidos(),
                item.totalUnidades(),
                item.importeAcumulado()
            )
        )
        .toList();
  }

  @Override
  public List<PedidoRevisionEstado> listarRevisiones(String estado) {
    String estadoNormalizado = normalizarEstado(estado);
    return pedidosServiceClient.obtenerRevisiones(estadoNormalizado);
  }

  @Override
  public EstadisticasRevision obtenerEstadisticasRevisiones() {
    List<PedidoRevisionEstado> revisiones = pedidosServiceClient.obtenerRevisiones(null);
    long totalPedidos = revisiones.size();
    long totalRevisados = revisiones.stream()
        .filter(PedidoRevisionEstado::revisado)
        .count();
    long totalPendientes = totalPedidos - totalRevisados;

    BigDecimal porcentajeRevisado = BigDecimal.ZERO;
    if (totalPedidos > 0) {
      porcentajeRevisado = BigDecimal.valueOf(totalRevisados)
          .multiply(BigDecimal.valueOf(100))
          .divide(BigDecimal.valueOf(totalPedidos), 2, RoundingMode.HALF_UP);
    }

    return new EstadisticasRevision(
        totalPedidos,
        totalRevisados,
        totalPendientes,
        porcentajeRevisado
    );
  }

  private String normalizarEstado(String estado) {
    if (estado == null || estado.isBlank()) {
      return null;
    }

    return switch (estado.trim().toUpperCase(Locale.ROOT)) {
      case "PENDIENTE" -> "PENDIENTE";
      case "REVISADO" -> "REVISADO";
      default -> throw new IllegalArgumentException(
          "Estado de revisión inválido: " + estado + ". Use PENDIENTE o REVISADO.");
    };
  }
}
