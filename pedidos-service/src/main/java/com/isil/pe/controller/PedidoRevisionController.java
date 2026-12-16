package com.isil.pe.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam; 
import org.springframework.web.bind.annotation.RestController;

import com.isil.pe.controller.dto.PedidoRevisionDetalleDto;
import com.isil.pe.controller.dto.RegistrarRevisionRequest;
import com.isil.pe.service.PedidoRevisionService;
import java.util.List;

@RestController
@RequestMapping("/api/v1/pedidos")
public class PedidoRevisionController {
    
  private final PedidoRevisionService pedidoRevisionService;

  public PedidoRevisionController(PedidoRevisionService pedidoRevisionService) {
    this.pedidoRevisionService = pedidoRevisionService;
  }

  @PostMapping("/{id}/revisiones")
  public ResponseEntity<PedidoRevisionDetalleDto> registrarRevision(
      @PathVariable("id") Long id,
      @RequestBody(required = false) RegistrarRevisionRequest request) {
    String observacion = request != null ? request.observacion() : null;
    PedidoRevisionDetalleDto respuesta = pedidoRevisionService.revisarPedido(id, observacion);
    return ResponseEntity.status(HttpStatus.CREATED).body(respuesta);
  }

  @GetMapping("/revisiones")
  public ResponseEntity<List<PedidoRevisionDetalleDto>> listarRevisiones(
      @RequestParam(name = "estado", required = false) String estado) {
    return ResponseEntity.ok(pedidoRevisionService.listarRevisiones(estado));
  }
   
}
