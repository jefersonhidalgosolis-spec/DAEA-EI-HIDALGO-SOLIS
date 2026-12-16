package com.isil.pe.reportes.dto;

import java.math.BigDecimal;

public record ResumenPedidosResponse(
    long totalPedidos,
    long totalUnidades,
    BigDecimal importeAcumulado,
    BigDecimal ticketPromedio
) { }
