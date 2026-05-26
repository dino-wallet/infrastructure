package ma.dinoinsure.auth.dto;

public record CreateOrUpdateUserDto(
        String googleId,
        String email,
        String name,
        String pictureUrl
) {}
