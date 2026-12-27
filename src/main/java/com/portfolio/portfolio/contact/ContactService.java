package com.portfolio.portfolio.contact;

import com.portfolio.portfolio.dto.ContactRequest;
import com.portfolio.portfolio.entity.ContactMessage;
import com.portfolio.portfolio.exception.ServiceUnavailableException;
import com.portfolio.portfolio.exception.TooManyRequestsException;
import com.portfolio.portfolio.repository.ContactMessageRepository;
import java.time.Duration;
import java.time.Instant;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

@Slf4j
@Service
@RequiredArgsConstructor
public class ContactService {

    private final ContactMessageRepository messages;
    private final BrevoMailer mailer;
    private final RateLimiter limiter;
    private final ContactProperties props;

    /** Pas de transaction globale : le message reste enregistré même si l'envoi échoue. */
    public void receive(ContactRequest request, String visitor) {
        if (StringUtils.hasText(request.website())) {
            // robot : on répond comme si tout allait bien, sans rien faire
            return;
        }
        if (!limiter.tryAcquire(visitor)
                || messages.countByCreatedAtAfter(Instant.now().minus(Duration.ofDays(1))) >= props.dailyLimit()) {
            throw new TooManyRequestsException("Trop de messages envoyés. Réessayez plus tard.");
        }
        ContactMessage message = new ContactMessage();
        message.setFullName(request.fullName().strip());
        message.setEmail(request.email().strip());
        message.setSubject(request.subject().strip());
        message.setMessage(request.message().strip());
        message = messages.save(message);
        try {
            mailer.send(message);
        } catch (RuntimeException e) {
            log.error("Envoi du message de contact {} impossible", message.getId(), e);
            throw new ServiceUnavailableException("Le message n'a pas pu être envoyé. Réessayez plus tard.");
        }
        message.setSent(true);
        messages.save(message);
    }
}
