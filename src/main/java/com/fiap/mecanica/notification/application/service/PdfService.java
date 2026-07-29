package com.fiap.mecanica.notification.application.service;

import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;

public interface PdfService {
  byte[] gerarOrcamentoPdf(OrcamentoGeradoNotificacaoEvent orcamento, OsSnapshot snapshot);
}
