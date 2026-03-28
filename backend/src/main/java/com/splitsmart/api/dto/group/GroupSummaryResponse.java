package com.splitsmart.api.dto.group;

import java.math.BigDecimal;
import java.time.Instant;

public record GroupSummaryResponse(
        Long id,
        String name,
        String description,
        String defaultCurrency,
        int memberCount,
        BigDecimal yourBalance,
        Instant lastActivityAt
) {
}
