package ma.dinoinsure.notification.dto;

import java.util.Map;

public record EmailEventDto(
        String to,
        String subject,
        String template,
        Map<String, String> vars
) {}
