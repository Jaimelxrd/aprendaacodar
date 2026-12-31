package mz.co.aprendaacodar.auth.service;

import mz.co.aprendaacodar.common.exception.BusinessException;
import mz.co.aprendaacodar.common.exception.ServiceUnavailableException;
import mz.co.aprendaacodar.user.entity.User;
import mz.co.aprendaacodar.user.repository.UserRepository;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Instant;
import java.util.Locale;

@Service
public class EmailVerificationService {
    private static final int MAX_ATTEMPTS = 5;
    private static final long CODE_LIFETIME_MINUTES = 10;
    private static final long RESEND_WAIT_SECONDS = 60;
    private final UserRepository users;
    private final PasswordEncoder passwords;
    private final ObjectProvider<EmailService> emailService;
    private final SecureRandom random = new SecureRandom();

    public EmailVerificationService(UserRepository users, PasswordEncoder passwords, ObjectProvider<EmailService> emailService) {
        this.users = users;
        this.passwords = passwords;
        this.emailService = emailService;
    }

    @Transactional
    public void sendCode(User user) {
        EmailService mailer = emailService.getIfAvailable();
        if (mailer == null) throw new ServiceUnavailableException("O envio de e-mail ainda nÃ£o estÃ¡ configurado.");

        Instant now = Instant.now();
        Instant sentAt = user.getEmailVerificationSentAt();
        if (sentAt != null && sentAt.plusSeconds(RESEND_WAIT_SECONDS).isAfter(now)) {
            throw new BusinessException("Aguarde um minuto antes de pedir outro cÃ³digo.");
        }

        String code = String.format(Locale.ROOT, "%06d", random.nextInt(1_000_000));
        user.setEmailVerificationCode(passwords.encode(code), now.plusSeconds(CODE_LIFETIME_MINUTES * 60), now);
        mailer.sendEmailVerification(user.getEmail(), user.getFirstName(), code);
    }

    @Transactional(noRollbackFor = BadCredentialsException.class)
    public User verify(String email, String code) {
        User user = users.findByEmailIgnoreCase(email.trim())
                .orElseThrow(() -> new BadCredentialsException("CÃ³digo invÃ¡lido ou expirado."));
        Instant now = Instant.now();
        if (user.isEmailVerified() || user.getEmailVerificationCodeHash() == null ||
                user.getEmailVerificationExpiresAt() == null || !user.getEmailVerificationExpiresAt().isAfter(now) ||
                user.getEmailVerificationAttempts() >= MAX_ATTEMPTS) {
            user.clearEmailVerificationCode();
            throw new BadCredentialsException("CÃ³digo invÃ¡lido ou expirado. PeÃ§a um novo cÃ³digo.");
        }

        if (!passwords.matches(code.trim(), user.getEmailVerificationCodeHash())) {
            if (user.recordEmailVerificationFailure() >= MAX_ATTEMPTS) user.clearEmailVerificationCode();
            throw new BadCredentialsException("CÃ³digo invÃ¡lido ou expirado. Verifique o cÃ³digo e tente novamente.");
        }

        user.setEmailVerified(true);
        user.clearEmailVerificationCode();
        user.setLastLoginAt(now);
        return user;
    }

    @Transactional
    public void resend(String email) {
        users.findByEmailIgnoreCase(email.trim())
                .filter(user -> !user.isEmailVerified())
                .filter(user -> user.getEmailVerificationSentAt() == null ||
                        !user.getEmailVerificationSentAt().plusSeconds(RESEND_WAIT_SECONDS).isAfter(Instant.now()))
                .ifPresent(this::sendCode);
    }
}
