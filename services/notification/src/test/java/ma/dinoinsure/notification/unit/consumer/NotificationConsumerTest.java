package ma.dinoinsure.notification.unit.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.dinoinsure.notification.client.ExpoPushClient;
import ma.dinoinsure.notification.client.ResendEmailClient;
import ma.dinoinsure.notification.client.SmsClient;
import ma.dinoinsure.notification.consumer.NotificationConsumer;
import ma.dinoinsure.notification.dto.EmailEventDto;
import ma.dinoinsure.notification.dto.PushEventDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationConsumerTest {

    @Mock
    private ExpoPushClient expoPushClient;
    @Mock
    private ResendEmailClient resendEmailClient;
    @Mock
    private SmsClient smsClient;
    @Spy
    private ObjectMapper objectMapper = new ObjectMapper();

    @InjectMocks
    private NotificationConsumer consumer;

    @Test
    void consumePush_shouldCallExpoPushClient() throws Exception {
        var event = new PushEventDto("user-1", "Police ajoutée", "Wafa Auto", Map.of("screen", "wallet"));
        String json = objectMapper.writeValueAsString(event);
        var record = new ConsumerRecord<>("notification.push", 0, 0L, null, json);

        consumer.consumePush(record);

        verify(expoPushClient).sendPush(eq("user-1"), eq("Police ajoutée"), eq("Wafa Auto"), any());
    }

    @Test
    void consumeEmail_shouldCallResendClient() throws Exception {
        var event = new EmailEventDto("test@test.com", "Police ajoutée", "policy_added",
                Map.of("insurerName", "Wafa"));
        String json = objectMapper.writeValueAsString(event);
        var record = new ConsumerRecord<>("notification.email", 0, 0L, null, json);

        consumer.consumeEmail(record);

        verify(resendEmailClient).sendEmail(any(EmailEventDto.class));
    }

    @Test
    void consumeOtp_shouldCallSmsClient() throws Exception {
        String json = "{\"phone\":\"+212661234567\",\"otpCode\":\"123456\",\"expiresAt\":\"2026-01-01T00:00:00Z\"}";
        var record = new ConsumerRecord<>("notification.otp", 0, 0L, null, json);

        consumer.consumeOtp(record);

        verify(smsClient).sendSms(eq("+212661234567"), contains("123456"));
    }

    @Test
    void consumePush_shouldNotThrow_whenInvalidJson() {
        var record = new ConsumerRecord<>("notification.push", 0, 0L, null, "invalid-json");

        consumer.consumePush(record);

        verifyNoInteractions(expoPushClient);
    }
}
