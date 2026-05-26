package ma.dinoinsure.notification.dto;

public record SmsEventDto(
        String phone,
        String message
) {}
