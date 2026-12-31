package mz.co.aprendaacodar.auth.service;

public interface EmailService {
    void sendPasswordReset(String recipient, String firstName, String resetUrl);
    void sendEmailVerification(String recipient, String firstName, String code);
    void sendNotification(String recipient, String subject, String text);
}
