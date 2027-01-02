package mz.co.aprendaacodar.notification;

import java.math.BigDecimal;
import java.util.List;

public record NotificationEmailEvent(
        Kind kind, List<Recipient> recipients, String studentName, String courseTitle,
        String lessonTitle, String questionContent, BigDecimal amount, String currency,
        String method, String transactionReference, String videoUrl) {
    public enum Kind { QUESTION, PAYMENT }
    public record Recipient(String email, String firstName) {}
    public static NotificationEmailEvent question(List<Recipient> recipients, String studentName, String courseTitle, String lessonTitle, String videoUrl, String content) {
        return new NotificationEmailEvent(Kind.QUESTION, recipients, studentName, courseTitle, lessonTitle, content, null, null, null, null, videoUrl);
    }
    public static NotificationEmailEvent payment(List<Recipient> recipients, String studentName, String courseTitle, BigDecimal amount, String currency, String method, String reference) {
        return new NotificationEmailEvent(Kind.PAYMENT, recipients, studentName, courseTitle, null, null, amount, currency, method, reference, null);
    }
}
