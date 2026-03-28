package com.splitsmart.api.dto.group;

import java.time.Instant;

public record GroupMemberResponse(
        Long id,
        String fullName,
        String email,
        String avatarColor,
        String role,
        Instant joinedAt
) {
}
