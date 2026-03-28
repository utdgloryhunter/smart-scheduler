package com.splitsmart.api.dto.analytics;

import java.math.BigDecimal;
import java.util.List;

public record AnalyticsResponse(
        BigDecimal totalSpentThisMonth,
        BigDecimal settledThisMonth,
        List<CategorySpendResponse> categoryBreakdown,
        List<MonthlyTrendResponse> monthlyTrend
) {
}
