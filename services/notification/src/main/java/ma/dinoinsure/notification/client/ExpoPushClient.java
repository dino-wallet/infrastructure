package ma.dinoinsure.notification.client;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.notification.dto.PushEventDto;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

import java.util.List;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class ExpoPushClient {

    private final WebClient.Builder webClientBuilder;

    @Value("${expo.access-token:}")
    private String accessToken;

    private static final String EXPO_PUSH_URL = "https://exp.host/--/api/v2/push/send";

    public void sendPush(String expoPushToken, String title, String body, Map<String, String> data) {
        if (expoPushToken == null || expoPushToken.isBlank()) {
            log.debug("No Expo push token — skipping push notification");
            return;
        }

        var payload = Map.of(
                "to", expoPushToken,
                "title", title,
                "body", body,
                "data", data
        );

        webClientBuilder.build()
                .post()
                .uri(EXPO_PUSH_URL)
                .header("Authorization", "Bearer " + accessToken)
                .bodyValue(payload)
                .retrieve()
                .bodyToMono(String.class)
                .subscribe(
                        response -> log.info("Push sent successfully"),
                        error -> log.error("Push send failed: {}", error.getMessage())
                );
    }
}
