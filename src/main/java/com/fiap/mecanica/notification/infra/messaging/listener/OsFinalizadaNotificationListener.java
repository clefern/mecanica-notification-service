package com.fiap.mecanica.notification.infra.messaging.listener;

import com.fiap.mecanica.notification.application.messaging.OsFinalizadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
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
public class OsFinalizadaNotificationListener {

  private final ProcessedNotificationJpaRepository processedRepo;
  private final NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @RabbitListener(queues = RabbitMqConfig.QUEUE_OS_FINALIZADA)
  @Transactional
  public void onOsFinalizada(OsFinalizadaNotificacaoEvent event) {
    String eventKey = "os-finalizada:" + event.osId();
    log.info("[MQ] Recebido OsFinalizadaNotificacaoEvent osId={}", event.osId());

    if (processedRepo.existsByEventKey(eventKey)) {
      log.warn("[MQ] Evento já processado eventKey={} — ignorando", eventKey);
      return;
    }

    try {
      notificacaoEmailApplicationService.enviarAvisoConclusao(event);
    } catch (Exception e) {
      log.error("[NOTIFICATION] Falha ao enviar email de conclusão para OS {}", event.osCodigo(), e);
    }

    processedRepo.save(
        ProcessedNotificationEntity.builder()
            .id(UUID.randomUUID())
            .eventKey(eventKey)
            .processedAt(LocalDateTime.now())
            .build());
  }
}
