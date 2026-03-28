package com.splitsmart.api.dto.user;

public record ProfileResponse(
        Long id,
        String fullName,
        String email,
        String avatarColor,
        String currencyPreference,
        String timezone,
        long unreadNotifications
) {
}
