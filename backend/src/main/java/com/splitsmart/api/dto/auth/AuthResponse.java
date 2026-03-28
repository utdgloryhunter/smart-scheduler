package com.splitsmart.api.dto.auth;

import com.splitsmart.api.dto.user.UserSummaryResponse;

public record AuthResponse(
        String token,
        UserSummaryResponse user
) {
}
