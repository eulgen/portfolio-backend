package com.portfolio.portfolio.contact;

import com.portfolio.portfolio.entity.ContactMessage;
import java.net.http.HttpClient;
import java.time.Duration;
import java.util.List;
import java.util.Map;
import org.springframework.http.MediaType;
import org.springframework.http.client.JdkClientHttpRequestFactory;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestClient;

/** Envoi par l'API HTTPS de Brevo (les ports SMTP sont bloqués sur Render gratuit). */
@Component
public class BrevoMailer {

    private final ContactProperties props;
    private final RestClient client;

    public BrevoMailer(ContactProperties props) {
        this.props = props;
        var factory = new JdkClientHttpRequestFactory(
                HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(5)).build());
        factory.setReadTimeout(Duration.ofSeconds(10));
        this.client = RestClient.builder().baseUrl(props.brevoUrl()).requestFactory(factory).build();
    }

    /** Lève une exception si Brevo refuse le message ou ne répond pas. */
    public void send(ContactMessage message) {
        if (!StringUtils.hasText(props.brevoApiKey())) {
            throw new IllegalStateException("BREVO_API_KEY n'est pas définie");
        }
        // repli pour les messageries sans HTML
        String text = """
                Nouveau message depuis le portfolio

                Nom    : %s
                Email  : %s
                Objet  : %s

                %s
                """.formatted(message.getFullName(), message.getEmail(), message.getSubject(), message.getMessage());
        client.post()
                .uri("/v3/smtp/email")
                .header("api-key", props.brevoApiKey())
                .contentType(MediaType.APPLICATION_JSON)
                .body(Map.of(
                        "sender", Map.of("email", props.sender(), "name", "Portfolio"),
                        "to", List.of(Map.of("email", props.recipient())),
                        // « Répondre » écrit directement au visiteur
                        "replyTo", Map.of("email", message.getEmail(), "name", message.getFullName()),
                        "subject", "[Portfolio] " + message.getSubject(),
                        "textContent", text,
                        "htmlContent", ContactEmail.html(message, props.siteUrl())))
                .retrieve()
                .toBodilessEntity();
    }
}
