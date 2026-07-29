package com.fiap.mecanica.notification.application.service;

import com.fiap.mecanica.notification.application.email.EmailAttachment;
import com.fiap.mecanica.notification.application.email.EmailMessage;
import com.fiap.mecanica.notification.application.email.EmailSender;
import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.messaging.OsCriadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.messaging.OsFinalizadaNotificacaoEvent;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.shared.kernel.security.ActionTokenService;
import com.fiap.mecanica.shared.kernel.security.DecisaoOrcamento;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class NotificacaoEmailApplicationService {

  private final EmailSender emailSender;
  private final ActionTokenService actionTokenService;

  @Value("${mecanica.mail.approval-base-url:}")
  private String approvalBaseUrl;

  public void enviarOrcamento(
      OrcamentoGeradoNotificacaoEvent orcamento, OsSnapshot snapshot, byte[] pdfBytes) {
    List<String> to = List.of(snapshot.clienteEmail());

    Map<String, Object> variables = new HashMap<>();
    variables.put("orcamento", orcamento);
    variables.put("snapshot", snapshot);

    String baseUrl = approvalBaseUrl == null || approvalBaseUrl.isBlank() ? "" : approvalBaseUrl;
    String normalizedBaseUrl = baseUrl.endsWith("/") ? baseUrl.substring(0, baseUrl.length() - 1) : baseUrl;
    String approveToken = actionTokenService.generate(orcamento.orcamentoId(), DecisaoOrcamento.APROVADO);
    String rejectToken = actionTokenService.generate(orcamento.orcamentoId(), DecisaoOrcamento.REPROVADO);
    String actionBase = normalizedBaseUrl + "?token=";
    variables.put("linkAprovarOrcamento", actionBase + approveToken);
    variables.put("linkRecusarOrcamento", actionBase + rejectToken);

    EmailAttachment attachment = null;
    if (pdfBytes != null && pdfBytes.length > 0) {
      String pdfName = "orcamento-" + orcamento.orcamentoCodigo() + ".pdf";
      attachment = new EmailAttachment(pdfName, pdfBytes, "application/pdf");
    }
    List<EmailAttachment> attachments = attachment != null ? List.of(attachment) : List.of();

    String veiculoDescricao =
        snapshot.veiculoPlaca() + " (" + snapshot.veiculoMarca() + " " + snapshot.veiculoModelo() + ")";

    EmailMessage message =
        new EmailMessage(
            to,
            List.of(),
            List.of(),
            "Seu orçamento do veículo " + veiculoDescricao + " está pronto: " + orcamento.orcamentoCodigo(),
            "email/orcamento-gerado",
            variables,
            attachments);

    emailSender.enviar(message);
  }

  public void enviarConfirmacaoAbertura(OsCriadaNotificacaoEvent os) {
    List<String> to = List.of(os.clienteEmail());
    Map<String, Object> variables = Map.of("os", os);

    String veiculoDescricao =
        os.veiculoPlaca() + " (" + os.veiculoMarca() + " " + os.veiculoModelo() + ")";

    EmailMessage message =
        new EmailMessage(
            to,
            List.of(),
            List.of(),
            "OS aberta para veículo " + veiculoDescricao + " - OS " + os.osCodigo(),
            "email/os-criada",
            variables,
            List.of());

    emailSender.enviar(message);
  }

  public void enviarAvisoConclusao(OsFinalizadaNotificacaoEvent os) {
    List<String> to = List.of(os.clienteEmail());
    Map<String, Object> variables = Map.of("os", os);

    String veiculoDescricao =
        os.veiculoPlaca() + " (" + os.veiculoMarca() + " " + os.veiculoModelo() + ")";

    EmailMessage message =
        new EmailMessage(
            to,
            List.of(),
            List.of(),
            "Seu veículo " + veiculoDescricao + " está pronto! OS: " + os.osCodigo(),
            "email/os-finalizada",
            variables,
            List.of());

    emailSender.enviar(message);
  }
}
