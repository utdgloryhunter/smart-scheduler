package com.splitsmart.api.dto.dashboard;

import java.math.BigDecimal;

public record BalanceCardResponse(
        Long otherUserId,
        String otherUserName,
        String otherUserAvatarColor,
        BigDecimal amount,
        String direction,
        String groupName
) {
}
