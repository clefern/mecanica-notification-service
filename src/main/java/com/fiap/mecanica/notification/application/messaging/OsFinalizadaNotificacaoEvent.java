package com.fiap.mecanica.notification.application.messaging;

import java.time.LocalDateTime;
import java.util.UUID;

public record OsFinalizadaNotificacaoEvent(
    UUID osId,
    String osCodigo,
    LocalDateTime dataEntrada,
    UUID clienteId,
    String clienteNome,
    String clienteEmail,
    UUID veiculoId,
    String veiculoPlaca,
    String veiculoMarca,
    String veiculoModelo,
    Integer veiculoAno) {}
