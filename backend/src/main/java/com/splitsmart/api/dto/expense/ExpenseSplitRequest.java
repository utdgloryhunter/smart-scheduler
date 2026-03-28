package com.splitsmart.api.dto.expense;

import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record ExpenseSplitRequest(
        @NotNull Long userId,
        BigDecimal amount,
        BigDecimal percentage
) {
}
