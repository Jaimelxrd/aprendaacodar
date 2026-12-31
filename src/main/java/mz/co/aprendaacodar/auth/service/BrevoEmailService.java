package mz.co.aprendaacodar.auth.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Service
@ConditionalOnProperty(prefix = "app.mail", name = "enabled", havingValue = "true")
@ConditionalOnProperty(prefix = "app.mail", name = "provider", havingValue = "brevo")
public class BrevoEmailService implements EmailService {
    private static final URI SEND_EMAIL_URI = URI.create("https://api.brevo.com/v3/smtp/email");
    private final String apiKey;
    private final String from;
    private final ObjectMapper objectMapper;
    private final HttpClient httpClient;

    public BrevoEmailService(
            @Value("${app.mail.brevo-api-key:}") String apiKey,
            @Value("${app.mail.from:}") String from,
            ObjectMapper objectMapper) {
        if (apiKey.isBlank()) throw new IllegalStateException("BREVO_API_KEY deve estar definido quando MAIL_PROVIDER=brevo.");
        if (from.isBlank()) throw new IllegalStateException("MAIL_FROM deve estar definido quando MAIL_PROVIDER=brevo.");
        this.apiKey = apiKey;
        this.from = from;
        this.objectMapper = objectMapper;
        this.httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(8)).build();
    }

    @Override
    public void sendPasswordReset(String recipient, String firstName, String resetUrl) {
        String subject = "Recuperação da palavra-passe — Aprenda a Codar";
        String text = "Olá, " + firstName + ".\n\nRecebemos um pedido para redefinir a palavra-passe da sua conta. " +
                "Use o link abaixo nos próximos 30 minutos:\n\n" + resetUrl +
                "\n\nSe não fez este pedido, ignore esta mensagem.";
        send(recipient, subject, text);
    }

    @Override
    public void sendEmailVerification(String recipient, String firstName, String code) {
        String subject = "Confirme o seu e-mail — Aprenda a Codar";
        String text = "Olá, " + firstName + ".\n\nUse este código para confirmar o seu e-mail: " + code +
                "\n\nO código expira em 10 minutos. Se não criou uma conta no Aprenda a Codar, ignore esta mensagem.";
        send(recipient, subject, text);
    }

    @Override
    public void sendNotification(String recipient, String subject, String text) {
        send(recipient, subject, text);
    }

    private void send(String recipient, String subject, String text) {
        try {
            byte[] body = objectMapper.writeValueAsBytes(Map.of(
                    "sender", Map.of("name", "Aprenda a Codar", "email", from),
                    "to", List.of(Map.of("email", recipient)),
                    "subject", subject,
                    "textContent", text));
            HttpRequest request = HttpRequest.newBuilder(SEND_EMAIL_URI)
                    .timeout(Duration.ofSeconds(20))
                    .header("api-key", apiKey)
                    .header("accept", "application/json")
                    .header("Content-Type", "application/json")
                    .POST(BodyPublishers.ofByteArray(body))
                    .build();
            HttpResponse<Void> response = httpClient.send(request, BodyHandlers.discarding());
            if (response.statusCode() < 200 || response.statusCode() >= 300) {
                throw new IllegalStateException("Brevo respondeu com HTTP " + response.statusCode() + ".");
            }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            throw new IllegalStateException("O envio pela Brevo foi interrompido.", ex);
        } catch (Exception ex) {
            throw new IllegalStateException("Não foi possível enviar o e-mail pela Brevo.", ex);
        }
    }
}