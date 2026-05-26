package ma.dinoinsure.notification.dto;

public record OtpEventDto(
        String phone,
        String otpCode,
        String expiresAt
) {}
