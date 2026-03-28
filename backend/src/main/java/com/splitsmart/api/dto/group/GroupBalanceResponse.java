package com.splitsmart.api.dto.group;

import java.math.BigDecimal;

public record GroupBalanceResponse(
        Long otherUserId,
        String otherUserName,
        String otherUserAvatarColor,
        BigDecimal amount,
        String direction,
        String groupName
) {
}
