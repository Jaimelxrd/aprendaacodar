package mz.co.aprendaacodar.auth.service;

import com.google.api.client.googleapis.auth.oauth2.GoogleIdToken;
import com.google.api.client.googleapis.auth.oauth2.GoogleIdTokenVerifier;
import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.jackson2.JacksonFactory;
import mz.co.aprendaacodar.common.exception.ServiceUnavailableException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.security.GeneralSecurityException;
import java.util.List;

@Service
public class GoogleIdentityService {
    private final String clientId;
    private volatile GoogleIdTokenVerifier verifier;

    public GoogleIdentityService(@Value("${app.google.client-id:}") String clientId) {
        this.clientId = clientId == null ? "" : clientId.trim();
    }

    public GoogleProfile verify(String credential) {
        if (clientId.isBlank()) {
            throw new ServiceUnavailableException("O login com Google ainda nÃ£o estÃ¡ configurado.");
        }
        try {
            GoogleIdToken token = verifier().verify(credential);
            if (token == null) throw new BadCredentialsException("NÃ£o foi possÃ­vel validar a conta Google.");
            GoogleIdToken.Payload payload = token.getPayload();
            if (!Boolean.TRUE.equals(payload.getEmailVerified())) {
                throw new BadCredentialsException("O e-mail da conta Google nÃ£o estÃ¡ verificado.");
            }
            String email = payload.getEmail();
            String subject = payload.getSubject();
            if (email == null || email.isBlank() || subject == null || subject.isBlank()) {
                throw new BadCredentialsException("A conta Google nÃ£o forneceu os dados necessÃ¡rios.");
            }
            String firstName = safeName(claim(payload, "given_name"), "Utilizador");
            String lastName = safeName(claim(payload, "family_name"), "Google");
            return new GoogleProfile(subject, email.trim().toLowerCase(), firstName, lastName);
        } catch (BadCredentialsException | ServiceUnavailableException exception) {
            throw exception;
        } catch (GeneralSecurityException | IOException exception) {
            throw new ServiceUnavailableException("NÃ£o foi possÃ­vel validar a conta Google neste momento.");
        }
    }

    private GoogleIdTokenVerifier verifier() throws GeneralSecurityException, IOException {
        GoogleIdTokenVerifier current = verifier;
        if (current == null) {
            synchronized (this) {
                current = verifier;
                if (current == null) {
                    current = new GoogleIdTokenVerifier.Builder(
                            GoogleNetHttpTransport.newTrustedTransport(), JacksonFactory.getDefaultInstance())
                            .setAudience(List.of(clientId))
                            .build();
                    verifier = current;
                }
            }
        }
        return current;
    }

    private String claim(GoogleIdToken.Payload payload, String name) {
        Object value = payload.get(name);
        return value instanceof String text ? text.trim() : "";
    }

    private String safeName(String value, String fallback) {
        String name = value == null || value.isBlank() ? fallback : value.trim();
        return name.length() > 80 ? name.substring(0, 80) : name;
    }

    public record GoogleProfile(String subject, String email, String firstName, String lastName) {}
}
