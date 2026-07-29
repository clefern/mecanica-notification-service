package com.fiap.mecanica.notification.infra.messaging.listener;

import com.fiap.mecanica.notification.application.messaging.OsCriadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshotRepositoryPort;
import com.fiap.mecanica.notification.infra.messaging.config.RabbitMqConfig;
import com.fiap.mecanica.notification.infra.persistence.entity.ProcessedNotificationEntity;
import com.fiap.mecanica.notification.infra.persistence.repository.ProcessedNotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class OsCriadaNotificationListener {

  private final ProcessedNotificationJpaRepository processedRepo;
  private final OsSnapshotRepositoryPort snapshotRepository;
  private final NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @RabbitListener(queues = RabbitMqConfig.QUEUE_OS_CRIADA)
  @Transactional
  public void onOsCriada(OsCriadaNotificacaoEvent event) {
    String eventKey = "os-criada:" + event.osId();
    log.info("[MQ] Recebido OsCriadaNotificacaoEvent osId={}", event.osId());

    if (processedRepo.existsByEventKey(eventKey)) {
      log.warn("[MQ] Evento já processado eventKey={} — ignorando", eventKey);
      return;
    }

    snapshotRepository.salvar(
        new OsSnapshot(
            event.osId(),
            event.osCodigo(),
            event.clienteNome(),
            event.clienteEmail(),
            event.veiculoPlaca(),
            event.veiculoMarca(),
            event.veiculoModelo(),
            event.veiculoAno()));

    try {
      notificacaoEmailApplicationService.enviarConfirmacaoAbertura(event);
    } catch (Exception e) {
      log.error("[NOTIFICATION] Falha ao enviar email de abertura para OS {}", event.osCodigo(), e);
    }

    processedRepo.save(
        ProcessedNotificationEntity.builder()
            .id(UUID.randomUUID())
            .eventKey(eventKey)
            .processedAt(LocalDateTime.now())
            .build());
  }
}
