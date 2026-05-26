package ma.dinoinsure.auth.dto;

public record ValidateTokenResultDto(
        boolean valid,
        String userId,
        String email
) {}
