package com.fiap.mecanica.notification.infra.messaging.listener;

import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
import com.fiap.mecanica.notification.application.service.PdfService;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshotRepositoryPort;
import com.fiap.mecanica.notification.infra.messaging.config.RabbitMqConfig;
import com.fiap.mecanica.notification.infra.persistence.entity.ProcessedNotificationEntity;
import com.fiap.mecanica.notification.infra.persistence.repository.ProcessedNotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrcamentoGeradoNotificationListener {

  private final ProcessedNotificationJpaRepository processedRepo;
  private final OsSnapshotRepositoryPort snapshotRepository;
  private final PdfService pdfService;
  private final NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @RabbitListener(queues = RabbitMqConfig.QUEUE_ORCAMENTO_GERADO)
  @Transactional
  public void onOrcamentoGerado(OrcamentoGeradoNotificacaoEvent event) {
    String eventKey = "orcamento-gerado:" + event.orcamentoId();
    log.info("[MQ] Recebido OrcamentoGeradoNotificacaoEvent orcamentoId={}", event.orcamentoId());

    if (processedRepo.existsByEventKey(eventKey)) {
      log.warn("[MQ] Evento já processado eventKey={} — ignorando", eventKey);
      return;
    }

    Optional<OsSnapshot> snapshot = snapshotRepository.buscarPorOsId(event.osId());
    if (snapshot.isEmpty()) {
      log.error(
          "[NOTIFICATION] Snapshot não encontrado para osId={} — orçamento chegou fora de ordem, "
              + "email não será enviado (sem retry indefinido)",
          event.osId());
      return;
    }

    try {
      byte[] pdfBytes = pdfService.gerarOrcamentoPdf(event, snapshot.get());
      notificacaoEmailApplicationService.enviarOrcamento(event, snapshot.get(), pdfBytes);
    } catch (Exception e) {
      log.error("[NOTIFICATION] Falha ao enviar email de orçamento {}", event.orcamentoCodigo(), e);
    }

    processedRepo.save(
        ProcessedNotificationEntity.builder()
            .id(UUID.randomUUID())
            .eventKey(eventKey)
            .processedAt(LocalDateTime.now())
            .build());
  }
}
