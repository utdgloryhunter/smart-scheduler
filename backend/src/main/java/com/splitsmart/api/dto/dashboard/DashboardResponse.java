package com.splitsmart.api.dto.dashboard;

import com.splitsmart.api.dto.analytics.AnalyticsResponse;
import com.splitsmart.api.dto.group.GroupSummaryResponse;
import com.splitsmart.api.dto.notification.NotificationResponse;
import com.splitsmart.api.dto.user.UserSummaryResponse;

import java.math.BigDecimal;
import java.util.List;

public record DashboardResponse(
        UserSummaryResponse user,
        BigDecimal totalOwedToYou,
        BigDecimal totalYouOwe,
        BigDecimal currentMonthSpend,
        List<GroupSummaryResponse> groups,
        List<BalanceCardResponse> balances,
        List<ActivityItemResponse> recentActivity,
        AnalyticsResponse analytics,
        List<NotificationResponse> notifications
) {
}
