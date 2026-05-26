package ma.dinoinsure.gateway.notification;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationPublisher {

    private final KafkaTemplate<String, String> kafka;
    private final ObjectMapper objectMapper;

    public void push(String userId, String title, String body, Map<String, String> data) {
        publish("notification.push", Map.of(
                "userId", userId,
                "title", title,
                "body", body,
                "data", data
        ));
    }

    public void otp(String phone, String otpCode) {
        publish("notification.otp", Map.of(
                "phone", phone,
                "otpCode", otpCode,
                "expiresAt", Instant.now().plusSeconds(300).toString()
        ));
    }

    public void email(String to, String subject, String template, Map<String, String> vars) {
        publish("notification.email", Map.of(
                "to", to,
                "subject", subject,
                "template", template,
                "vars", vars
        ));
    }

    private void publish(String topic, Object event) {
        try {
            kafka.send(topic, objectMapper.writeValueAsString(event));
        } catch (JsonProcessingException e) {
            log.error("Failed to publish to {}: {}", topic, e.getMessage());
        }
    }
}
