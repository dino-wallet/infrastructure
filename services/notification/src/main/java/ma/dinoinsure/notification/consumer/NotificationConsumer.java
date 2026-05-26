package ma.dinoinsure.notification.consumer;

import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import ma.dinoinsure.notification.client.ExpoPushClient;
import ma.dinoinsure.notification.client.ResendEmailClient;
import ma.dinoinsure.notification.client.SmsClient;
import ma.dinoinsure.notification.dto.EmailEventDto;
import ma.dinoinsure.notification.dto.OtpEventDto;
import ma.dinoinsure.notification.dto.PushEventDto;
import ma.dinoinsure.notification.dto.SmsEventDto;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
@Slf4j
public class NotificationConsumer {

    private final ExpoPushClient expoPushClient;
    private final ResendEmailClient resendEmailClient;
    private final SmsClient smsClient;
    private final ObjectMapper objectMapper;

    @KafkaListener(topics = "notification.push", groupId = "notification-service")
    public void consumePush(ConsumerRecord<String, String> record) {
        try {
            PushEventDto event = objectMapper.readValue(record.value(), PushEventDto.class);
            log.info("Processing push notification for user: {}", event.userId());
            expoPushClient.sendPush(event.userId(), event.title(), event.body(), event.data());
        } catch (Exception e) {
            log.error("Failed to process push event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "notification.otp", groupId = "notification-service")
    public void consumeOtp(ConsumerRecord<String, String> record) {
        try {
            OtpEventDto event = objectMapper.readValue(record.value(), OtpEventDto.class);
            log.info("Processing OTP for phone: {}", maskPhone(event.phone()));
            String message = String.format("Votre code Dino : %s. Valide 5 minutes.", event.otpCode());
            smsClient.sendSms(event.phone(), message);
        } catch (Exception e) {
            log.error("Failed to process OTP event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "notification.email", groupId = "notification-service")
    public void consumeEmail(ConsumerRecord<String, String> record) {
        try {
            EmailEventDto event = objectMapper.readValue(record.value(), EmailEventDto.class);
            log.info("Processing email to: {}", event.to());
            resendEmailClient.sendEmail(event);
        } catch (Exception e) {
            log.error("Failed to process email event: {}", e.getMessage());
        }
    }

    @KafkaListener(topics = "notification.sms", groupId = "notification-service")
    public void consumeSms(ConsumerRecord<String, String> record) {
        try {
            SmsEventDto event = objectMapper.readValue(record.value(), SmsEventDto.class);
            log.info("Processing SMS to: {}", maskPhone(event.phone()));
            smsClient.sendSms(event.phone(), event.message());
        } catch (Exception e) {
            log.error("Failed to process SMS event: {}", e.getMessage());
        }
    }

    private String maskPhone(String phone) {
        if (phone == null || phone.length() < 4) return "***";
        return phone.substring(0, phone.length() - 4) + "****";
    }
}
