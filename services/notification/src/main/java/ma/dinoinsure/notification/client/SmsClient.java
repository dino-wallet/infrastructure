package ma.dinoinsure.notification.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class SmsClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${twilio.sid}")
    private String twilioSid;

    @Value("${twilio.auth-token}")
    private String twilioAuthToken;

    @Value("${twilio.from-number:+12015555555}")
    private String fromNumber;

    public void sendSms(String toPhone, String message) {
        String url = String.format("https://api.twilio.com/2010-04-01/Accounts/%s/Messages.json", twilioSid);

        webClientBuilder.build()
                .post()
                .uri(url)
                .headers(h -> h.setBasicAuth(twilioSid, twilioAuthToken))
                .bodyValue(Map.of(
                        "To", toPhone,
                        "From", fromNumber,
                        "Body", message
                ))
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                        response -> log.info("SMS sent to {}", toPhone),
                        error -> log.error("SMS send failed: {}", error.getMessage())
                );
    }
}
