package com.isil.edu.pe.pedidos.reportes.client;

import com.isil.edu.pe.pedidos.reportes.controller.dto.PedidoRevisionResponse;
import com.isil.edu.pe.pedidos.reportes.exception.PedidosServiceNoDisponibleException;
import com.isil.edu.pe.pedidos.reportes.service.domain.PedidoRevisionEstado; 
import java.util.List;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;  
import org.springframework.web.client.RestClientResponseException;

@Component
public class PedidosServiceRestClient implements PedidosServiceClient {

  private final RestClient restClient;
  private final String baseUrl;

  public PedidosServiceRestClient(
      @Qualifier("pedidosServiceHttpClient") RestClient restClient,
      @Value("${pedidos.client.base-url:http://pedidos-service}") String baseUrl) {
    this.restClient = restClient;
    this.baseUrl = baseUrl;
  }

  @Override
  public List<PedidoRevisionEstado> obtenerRevisiones(String estado) {
    try {
      List<PedidoRevisionResponse> response;
      if (estado != null && !estado.isBlank()) {
        response = restClient.get()
            .uri(baseUrl + "/api/v1/pedidos/revisiones?estado={estado}", estado)
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(new ParameterizedTypeReference<List<PedidoRevisionResponse>>() { });
      } else {
        response = restClient.get()
            .uri(baseUrl + "/api/v1/pedidos/revisiones")
            .accept(MediaType.APPLICATION_JSON)
            .retrieve()
            .body(new ParameterizedTypeReference<List<PedidoRevisionResponse>>() { });
      }

      if (response == null) {
        return List.of();
      }

      return response.stream()
          .map(item -> new PedidoRevisionEstado(
              item.pedidoId(),
              item.cliente(),
              item.productoCodigo(),
              item.productoNombre(),
              item.total(),
              item.revisado(),
              item.observacion(),
              item.fechaRevision()
          ))
          .toList();
    } catch (RestClientResponseException | ResourceAccessException e) {
      throw noDisponible(e);
    }
  }
 
    private  PedidosServiceNoDisponibleException noDisponible(Exception e) {
    return new  PedidosServiceNoDisponibleException(
        "pedidos-reportes-service no está disponible. Verifique que se ejecute en el puerto 8085.", e);
  }
}
