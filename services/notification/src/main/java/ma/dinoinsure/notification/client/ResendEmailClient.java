package ma.dinoinsure.notification.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.notification.dto.EmailEventDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ResendEmailClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${resend.api-key}")
    private String apiKey;

    @Value("${resend.from-email:noreply@dino.insure}")
    private String fromEmail;

    public void sendEmail(EmailEventDto event) {
        var payload = Map.of(
                "from", fromEmail,
                "to", List.of(event.to()),
                "subject", event.subject(),
                "html", buildHtml(event.template(), event.vars())
        );

        webClientBuilder.build()
                .post()
                .uri("https://api.resend.com/emails")
                .header("Authorization", "Bearer " + apiKey)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                        response -> log.info("Email sent to {}", event.to()),
                        error -> log.error("Email send failed: {}", error.getMessage())
                );
    }

    private String buildHtml(String template, Map<String, String> vars) {
        return switch (template) {
            case "policy_added" -> String.format(
                    "<p>Votre police <strong>%s %s</strong> a été ajoutée à votre portefeuille Dino.</p>",
                    vars.getOrDefault("insurerName", ""), vars.getOrDefault("policyType", "")
            );
            case "welcome" -> "<p>Bienvenue sur Dino — votre assistant assurance intelligent.</p>";
            default -> "<p>Notification Dino</p>";
        };
    }
}
