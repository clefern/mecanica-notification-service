package com.fiap.mecanica.notification.application.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;

import com.fiap.mecanica.notification.application.email.EmailMessage;
import com.fiap.mecanica.notification.application.email.EmailSender;
import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.messaging.OsCriadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.messaging.OsFinalizadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.shared.kernel.security.ActionTokenService;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.test.util.ReflectionTestUtils;

class NotificacaoEmailApplicationServiceTest {

  private EmailSender emailSender;
  private NotificacaoEmailApplicationService service;

  @BeforeEach
  void setUp() {
    emailSender = mock(EmailSender.class);
    ActionTokenService actionTokenService = new ActionTokenService("test-secret", 1440);
    service = new NotificacaoEmailApplicationService(emailSender, actionTokenService);
    ReflectionTestUtils.setField(
        service, "approvalBaseUrl", "http://localhost/api/billing/integracoes/orcamentos/aprovacao");
  }

  @Test
  @DisplayName("Deve enviar email de abertura com destinatário e assunto corretos")
  void shouldSendConfirmacaoAbertura() {
    OsCriadaNotificacaoEvent event =
        new OsCriadaNotificacaoEvent(
            UUID.randomUUID(), "OS-001", LocalDateTime.now(),
            UUID.randomUUID(), "Maria Silva", "maria@example.com",
            UUID.randomUUID(), "ABC-1234", "Fiat", "Uno", 2015);

    service.enviarConfirmacaoAbertura(event);

    ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
    verify(emailSender).enviar(captor.capture());
    EmailMessage message = captor.getValue();

    assertThat(message.getTo()).containsExactly("maria@example.com");
    assertThat(message.getSubject()).contains("OS-001").contains("ABC-1234");
    assertThat(message.getTemplateName()).isEqualTo("email/os-criada");
  }

  @Test
  @DisplayName("Deve enviar email de conclusão com destinatário e assunto corretos")
  void shouldSendAvisoConclusao() {
    OsFinalizadaNotificacaoEvent event =
        new OsFinalizadaNotificacaoEvent(
            UUID.randomUUID(), "OS-002", LocalDateTime.now(),
            UUID.randomUUID(), "João Souza", "joao@example.com",
            UUID.randomUUID(), "XYZ-5678", "VW", "Gol", 2020);

    service.enviarAvisoConclusao(event);

    ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
    verify(emailSender).enviar(captor.capture());
    EmailMessage message = captor.getValue();

    assertThat(message.getTo()).containsExactly("joao@example.com");
    assertThat(message.getSubject()).contains("OS-002");
    assertThat(message.getTemplateName()).isEqualTo("email/os-finalizada");
  }

  @Test
  @DisplayName("Deve anexar PDF e gerar links de aprovação/recusa válidos no email de orçamento")
  void shouldSendOrcamentoWithPdfAndApprovalLinks() {
    UUID orcamentoId = UUID.randomUUID();
    OrcamentoGeradoNotificacaoEvent orcamento =
        new OrcamentoGeradoNotificacaoEvent(
            UUID.randomUUID(), orcamentoId, "ORC-001",
            LocalDateTime.now(), LocalDateTime.now().plusDays(30),
            BigDecimal.TEN, BigDecimal.TEN, BigDecimal.ONE, BigDecimal.valueOf(21),
            List.of());
    OsSnapshot snapshot =
        new OsSnapshot(orcamento.osId(), "OS-001", "Maria Silva", "maria@example.com",
            "ABC-1234", "Fiat", "Uno", 2015);

    service.enviarOrcamento(orcamento, snapshot, "conteudo-pdf".getBytes());

    ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
    verify(emailSender).enviar(captor.capture());
    EmailMessage message = captor.getValue();

    assertThat(message.getTo()).containsExactly("maria@example.com");
    assertThat(message.getAttachments()).hasSize(1);
    assertThat(message.getAttachments().get(0).getFilename()).isEqualTo("orcamento-ORC-001.pdf");
    assertThat(message.getVariables().get("linkAprovarOrcamento").toString())
        .startsWith("http://localhost/api/billing/integracoes/orcamentos/aprovacao?token=");
    assertThat(message.getVariables().get("linkRecusarOrcamento").toString())
        .startsWith("http://localhost/api/billing/integracoes/orcamentos/aprovacao?token=");
  }

  @Test
  @DisplayName("Não deve anexar PDF quando os bytes estiverem vazios")
  void shouldNotAttachEmptyPdf() {
    OrcamentoGeradoNotificacaoEvent orcamento =
        new OrcamentoGeradoNotificacaoEvent(
            UUID.randomUUID(), UUID.randomUUID(), "ORC-002",
            LocalDateTime.now(), LocalDateTime.now().plusDays(30),
            BigDecimal.ONE, BigDecimal.ONE, BigDecimal.ONE, BigDecimal.valueOf(3),
            List.of());
    OsSnapshot snapshot =
        new OsSnapshot(orcamento.osId(), "OS-002", "João Souza", "joao@example.com",
            "XYZ-5678", "VW", "Gol", 2020);

    service.enviarOrcamento(orcamento, snapshot, new byte[0]);

    ArgumentCaptor<EmailMessage> captor = ArgumentCaptor.forClass(EmailMessage.class);
    verify(emailSender).enviar(captor.capture());
    assertThat(captor.getValue().getAttachments()).isEmpty();
  }
}
