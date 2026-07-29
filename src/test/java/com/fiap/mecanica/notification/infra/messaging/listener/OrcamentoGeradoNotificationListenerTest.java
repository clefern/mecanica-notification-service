package com.fiap.mecanica.notification.infra.messaging.listener;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
import com.fiap.mecanica.notification.application.service.PdfService;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshotRepositoryPort;
import com.fiap.mecanica.notification.infra.persistence.repository.ProcessedNotificationJpaRepository;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OrcamentoGeradoNotificationListenerTest {

  @Mock ProcessedNotificationJpaRepository processedRepo;
  @Mock OsSnapshotRepositoryPort snapshotRepository;
  @Mock PdfService pdfService;
  @Mock NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @InjectMocks OrcamentoGeradoNotificationListener listener;

  private OrcamentoGeradoNotificacaoEvent evento(UUID osId, UUID orcamentoId) {
    return new OrcamentoGeradoNotificacaoEvent(
        osId, orcamentoId, "ORC-001",
        LocalDateTime.now(), LocalDateTime.now().plusDays(30),
        BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(21),
        List.of());
  }

  @Test
  void onOrcamentoGerado_comSnapshot_deveGerarPdfEEnviarEmail() {
    UUID osId = UUID.randomUUID();
    UUID orcamentoId = UUID.randomUUID();
    OrcamentoGeradoNotificacaoEvent event = evento(osId, orcamentoId);
    OsSnapshot snapshot = new OsSnapshot(osId, "OS-001", "Maria", "maria@example.com",
        "ABC-1234", "Fiat", "Uno", 2015);

    when(processedRepo.existsByEventKey("orcamento-gerado:" + orcamentoId)).thenReturn(false);
    when(snapshotRepository.buscarPorOsId(osId)).thenReturn(Optional.of(snapshot));
    when(pdfService.gerarOrcamentoPdf(event, snapshot)).thenReturn("pdf".getBytes());

    listener.onOrcamentoGerado(event);

    verify(notificacaoEmailApplicationService).enviarOrcamento(event, snapshot, "pdf".getBytes());
    verify(processedRepo).save(any());
  }

  @Test
  void onOrcamentoGerado_semSnapshot_naoDeveEnviarEmailNemMarcarProcessado() {
    UUID osId = UUID.randomUUID();
    UUID orcamentoId = UUID.randomUUID();
    OrcamentoGeradoNotificacaoEvent event = evento(osId, orcamentoId);

    when(processedRepo.existsByEventKey("orcamento-gerado:" + orcamentoId)).thenReturn(false);
    when(snapshotRepository.buscarPorOsId(osId)).thenReturn(Optional.empty());

    listener.onOrcamentoGerado(event);

    verify(notificacaoEmailApplicationService, never()).enviarOrcamento(any(), any(), any());
    verify(processedRepo, never()).save(any());
  }

  @Test
  void onOrcamentoGerado_eventoJaProcessado_deveIgnorar() {
    UUID osId = UUID.randomUUID();
    UUID orcamentoId = UUID.randomUUID();
    OrcamentoGeradoNotificacaoEvent event = evento(osId, orcamentoId);

    when(processedRepo.existsByEventKey("orcamento-gerado:" + orcamentoId)).thenReturn(true);

    listener.onOrcamentoGerado(event);

    verify(snapshotRepository, never()).buscarPorOsId(any());
    verify(notificacaoEmailApplicationService, never()).enviarOrcamento(any(), any(), any());
  }
}
