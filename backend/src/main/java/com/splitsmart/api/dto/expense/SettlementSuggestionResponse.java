package com.splitsmart.api.dto.expense;

import java.math.BigDecimal;

public record SettlementSuggestionResponse(
        Long fromUserId,
        String fromUserName,
        String fromUserAvatarColor,
        Long toUserId,
        String toUserName,
        String toUserAvatarColor,
        BigDecimal amount
) {
}
