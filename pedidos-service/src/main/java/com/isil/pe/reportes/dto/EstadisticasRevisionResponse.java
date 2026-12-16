package com.isil.pe.reportes.dto;
 
import java.math.BigDecimal;

public record EstadisticasRevisionResponse(
    long totalPedidos,
    long totalRevisados,
    long totalPendientes,
    BigDecimal porcentajeRevisado
) {
}