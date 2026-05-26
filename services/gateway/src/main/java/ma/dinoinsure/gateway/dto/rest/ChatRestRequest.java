package ma.dinoinsure.gateway.dto.rest;

public record ChatRestRequest(
        String message,
        String language,
        String conversationId
) {}
