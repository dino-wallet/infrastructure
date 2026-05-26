package ma.dinoinsure.auth.dto;

import java.util.UUID;

public record UserDto(
        UUID id,
        String email,
        String name,
        String pictureUrl,
        String preferredLanguage,
        String expoPushToken
) {}
