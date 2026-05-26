package ma.dinoinsure.gateway.dto.rest;

public record AuthResponse(
        String accessToken,
        String refreshToken,
        UserRestResponse user
) {}
