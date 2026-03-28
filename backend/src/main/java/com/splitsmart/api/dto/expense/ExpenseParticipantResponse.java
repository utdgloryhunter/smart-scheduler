package com.splitsmart.api.dto.expense;

import java.math.BigDecimal;

public record ExpenseParticipantResponse(
        Long userId,
        String userName,
        String avatarColor,
        BigDecimal amountOwed,
        BigDecimal percentage
) {
}
