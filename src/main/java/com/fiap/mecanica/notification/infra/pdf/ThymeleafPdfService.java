package com.fiap.mecanica.notification.infra.pdf;

import com.fiap.mecanica.notification.application.messaging.OrcamentoGeradoNotificacaoEvent;
import com.fiap.mecanica.notification.application.service.PdfService;
import com.fiap.mecanica.notification.application.snapshot.OsSnapshot;
import com.fiap.mecanica.notification.infra.exception.PdfGenerationException;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;
import org.xhtmlrenderer.pdf.ITextRenderer;

@Service
@RequiredArgsConstructor
public class ThymeleafPdfService implements PdfService {

  private final TemplateEngine templateEngine;

  @Override
  public byte[] gerarOrcamentoPdf(OrcamentoGeradoNotificacaoEvent orcamento, OsSnapshot snapshot) {
    Context context = new Context();
    context.setVariable("orcamento", orcamento);
    context.setVariable("snapshot", snapshot);

    try (ByteArrayOutputStream outputStream = new ByteArrayOutputStream()) {
      String html = templateEngine.process("pdf/orcamento-pdf", context);

      ITextRenderer renderer = new ITextRenderer();
      renderer.setDocumentFromString(html);
      renderer.layout();
      renderer.createPDF(outputStream);
      return outputStream.toByteArray();
    } catch (IOException | RuntimeException e) {
      throw new PdfGenerationException("Erro ao gerar PDF do orçamento", e);
    }
  }
}
