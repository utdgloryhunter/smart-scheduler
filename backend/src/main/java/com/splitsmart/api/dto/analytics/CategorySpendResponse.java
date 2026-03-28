package com.splitsmart.api.dto.analytics;

import java.math.BigDecimal;

public record CategorySpendResponse(
        String category,
        BigDecimal amount,
        double percentage
) {
}
