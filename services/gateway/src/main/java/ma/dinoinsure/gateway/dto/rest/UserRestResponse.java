package ma.dinoinsure.gateway.dto.rest;

public record UserRestResponse(
        String id,
        String email,
        String name,
        String pictureUrl,
        String preferredLanguage
) {}
