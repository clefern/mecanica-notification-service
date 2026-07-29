package com.fiap.mecanica.notification.infra.exception;

public class PdfGenerationException extends RuntimeException {
  public PdfGenerationException(String message, Throwable cause) {
    super(message, cause);
  }
}
