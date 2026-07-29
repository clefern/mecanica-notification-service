package com.fiap.mecanica.notification.infra.messaging.listener;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.fiap.mecanica.notification.application.messaging.OsCriadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.NotificacaoEmailApplicationService;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshotRepositoryPort;
import com.fiap.mecanica.notification.infra.persistence.repository.ProcessedNotificationJpaRepository;
import java.time.LocalDateTime;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class OsCriadaNotificationListenerTest {

  @Mock ProcessedNotificationJpaRepository processedRepo;
  @Mock OsSnapshotRepositoryPort snapshotRepository;
  @Mock NotificacaoEmailApplicationService notificacaoEmailApplicationService;

  @InjectMocks OsCriadaNotificationListener listener;

  @Test
  void onOsCriada_novoEvento_deveSalvarSnapshotEEnviarEmail() {
    OsCriadaNotificacaoEvent event =
        new OsCriadaNotificacaoEvent(
            UUID.randomUUID(), "OS-001", LocalDateTime.now(),
            UUID.randomUUID(), "Maria", "maria@example.com",
            UUID.randomUUID(), "ABC-1234", "Fiat", "Uno", 2015);
    when(processedRepo.existsByEventKey("os-criada:" + event.osId())).thenReturn(false);

    listener.onOsCriada(event);

    ArgumentCaptor<OsSnapshot> captor = ArgumentCaptor.forClass(OsSnapshot.class);
    verify(snapshotRepository).salvar(captor.capture());
    assertThat(captor.getValue().osId()).isEqualTo(event.osId());

    verify(notificacaoEmailApplicationService).enviarConfirmacaoAbertura(event);
    verify(processedRepo).save(any());
  }

  @Test
  void onOsCriada_eventoJaProcessado_deveIgnorar() {
    OsCriadaNotificacaoEvent event =
        new OsCriadaNotificacaoEvent(
            UUID.randomUUID(), "OS-002", LocalDateTime.now(),
            UUID.randomUUID(), "João", "joao@example.com",
            UUID.randomUUID(), "XYZ-5678", "VW", "Gol", 2020);
    when(processedRepo.existsByEventKey("os-criada:" + event.osId())).thenReturn(true);

    listener.onOsCriada(event);

    verify(snapshotRepository, never()).salvar(any());
    verify(notificacaoEmailApplicationService, never()).enviarConfirmacaoAbertura(any());
    verify(processedRepo, never()).save(any());
  }
}
