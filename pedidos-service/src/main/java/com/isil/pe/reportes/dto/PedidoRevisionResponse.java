package com.isil.pe.reportes.dto;
 
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record PedidoRevisionResponse(
    Long pedidoId,
    String cliente,
    String productoCodigo,
    String productoNombre,
    BigDecimal total,
    boolean revisado,
    String observacion,
    LocalDateTime fechaRevision
) {
}
