package com.fiap.mecanica.notification.application.snapshot;

import java.util.UUID;

public record OsSnapshot(
    UUID osId,
    String osCodigo,
    String clienteNome,
    String clienteEmail,
    String veiculoPlaca,
    String veiculoMarca,
    String veiculoModelo,
    Integer veiculoAno) {}
