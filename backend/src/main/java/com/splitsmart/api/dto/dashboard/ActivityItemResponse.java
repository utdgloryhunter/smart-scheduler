package com.splitsmart.api.dto.dashboard;

import java.time.Instant;

public record ActivityItemResponse(
        Long id,
        String title,
        String description,
        String eventType,
        Instant createdAt,
        Long groupId,
        String groupName,
        String actorName
) {
}
