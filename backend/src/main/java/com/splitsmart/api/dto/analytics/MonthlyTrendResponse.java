package com.splitsmart.api.dto.analytics;

import java.math.BigDecimal;

public record MonthlyTrendResponse(
        String monthLabel,
        BigDecimal amount
) {
}
