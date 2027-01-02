package mz.co.aprendaacodar.notification;

import mz.co.aprendaacodar.auth.service.EmailService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;
import org.springframework.transaction.event.TransactionalEventListener;
import org.springframework.transaction.event.TransactionPhase;

@Component
public class NotificationEmailListener {
    private static final Logger log = LoggerFactory.getLogger(NotificationEmailListener.class);
    private final ObjectProvider<EmailService> emailService;
    public NotificationEmailListener(ObjectProvider<EmailService> emailService) { this.emailService = emailService; }

    @TransactionalEventListener(phase = TransactionPhase.AFTER_COMMIT)
    public void send(NotificationEmailEvent event) {
        EmailService mailer = emailService.getIfAvailable();
        if (mailer == null) { log.warn("E-mail de notificação não enviado: serviço de e-mail não configurado."); return; }
        String subject;
        String template;
        if (event.kind() == NotificationEmailEvent.Kind.QUESTION) {
            subject = "Nova dúvida sobre " + event.courseTitle() + " — Aprenda a Codar";
            template = "Olá, %s.\n\n%s colocou uma dúvida no curso %s, aula %s.\nVídeo da aula: %s\n\nDúvida:\n%s\n\nAceda ao painel para responder.";
            template = template.formatted("%s", event.studentName(), event.courseTitle(), event.lessonTitle(), event.videoUrl(), event.questionContent());
        } else {
            subject = "Novo pagamento para validar — " + event.courseTitle();
            template = "Olá, %s.\n\n%s submeteu um pagamento para o curso %s.\nValor: %s %s\nMétodo: %s\nContacto usado para pagar: %s\n\nAceda ao painel administrativo para validar o pagamento.";
            template = template.formatted("%s", event.studentName(), event.courseTitle(), event.amount(), event.currency(), event.method(), event.transactionReference());
        }
        for (NotificationEmailEvent.Recipient recipient : event.recipients()) {
            try {
                String text = template.replaceFirst("%s", java.util.regex.Matcher.quoteReplacement(recipient.firstName()));
                mailer.sendNotification(recipient.email(), subject, text);
            } catch (RuntimeException ex) {
                log.error("Falha ao enviar e-mail de notificação {} para {}.", event.kind(), recipient.email(), ex);
            }
        }
    }
}
