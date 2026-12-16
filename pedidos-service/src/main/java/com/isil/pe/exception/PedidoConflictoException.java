package com.isil.pe.exception;

public class PedidoConflictoException extends RuntimeException {

  public PedidoConflictoException(String message) {
    super(message);
  }

  public PedidoConflictoException(String message, Throwable cause) {
    super(message, cause);
  }
}