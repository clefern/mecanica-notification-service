package com.fiap.mecanica.notification.infra.messaging.listener;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiap.mecanica.notification.application.messaging.OsFinalizadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
import com.fiap.mecanica.notification.infra.persistence.repository.ProcessedNotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OsFinalizadaNotificationListenerTest {

  @Mock ProcessedNotificationJpaRepository processedRepo;
  @Mock NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @InjectMocks OsFinalizadaNotificationListener listener;

  @Test
  void onOsFinalizada_novoEvento_deveEnviarEmail() {
    OsFinalizadaNotificacaoEvent event =
        new OsFinalizadaNotificacaoEvent(
            UUID.randomUUID(), "OS-001", LocalDateTime.now(),
            UUID.randomUUID(), "Maria", "maria@example.com",
            UUID.randomUUID(), "ABC-1234", "Fiat", "Uno", 2015);
    when(processedRepo.existsByEventKey("os-finalizada:" + event.osId())).thenReturn(false);

    listener.onOsFinalizada(event);

    verify(notificacaoEmailApplicationService).enviarAvisoConclusao(event);
    verify(processedRepo).save(any());
  }

  @Test
  void onOsFinalizada_eventoJaProcessado_deveIgnorar() {
    OsFinalizadaNotificacaoEvent event =
        new OsFinalizadaNotificacaoEvent(
            UUID.randomUUID(), "OS-002", LocalDateTime.now(),
            UUID.randomUUID(), "João", "joao@example.com",
            UUID.randomUUID(), "XYZ-5678", "VW", "Gol", 2020);
    when(processedRepo.existsByEventKey("os-finalizada:" + event.osId())).thenReturn(true);

    listener.onOsFinalizada(event);

    verify(notificacaoEmailApplicationService, never()).enviarAvisoConclusao(any());
    verify(processedRepo, never()).save(any());
  }
}
