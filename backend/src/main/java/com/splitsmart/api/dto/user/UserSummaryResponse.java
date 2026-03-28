package com.splitsmart.api.dto.user;

public record UserSummaryResponse(
        Long id,
        String fullName,
        String email,
        String avatarColor,
        String currencyPreference
) {
}
