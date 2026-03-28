package com.splitsmart.api.dto.notification;

import java.time.Instant;

public record NotificationResponse(
        Long id,
        String title,
        String body,
        String type,
        boolean read,
        Instant createdAt,
        String link
) {
}
