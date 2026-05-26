package ma.dinoinsure.notification.dto;

import java.util.Map;

public record PushEventDto(
        String userId,
        String title,
        String body,
        Map<String, String> data
) {}
