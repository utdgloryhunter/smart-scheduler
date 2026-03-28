package com.splitsmart.api.service;

import com.splitsmart.api.dto.analytics.AnalyticsResponse;
import com.splitsmart.api.dto.dashboard.ActivityItemResponse;
import com.splitsmart.api.dto.dashboard.BalanceCardResponse;
import com.splitsmart.api.dto.dashboard.DashboardResponse;
import com.splitsmart.api.dto.group.GroupBalanceResponse;
import com.splitsmart.api.dto.group.GroupSummaryResponse;
import com.splitsmart.api.dto.notification.NotificationResponse;
import com.splitsmart.api.dto.user.UserSummaryResponse;
import com.splitsmart.api.entity.AppUser;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.Comparator;
import java.util.List;

@Service
public class DashboardService {

    private final UserContextService userContextService;
    private final GroupService groupService;
    private final ExpenseService expenseService;
    private final ActivityService activityService;
    private final AnalyticsService analyticsService;
    private final NotificationService notificationService;

    public DashboardService(UserContextService userContextService,
                            GroupService groupService,
                            ExpenseService expenseService,
                            ActivityService activityService,
                            AnalyticsService analyticsService,
                            NotificationService notificationService) {
        this.userContextService = userContextService;
        this.groupService = groupService;
        this.expenseService = expenseService;
        this.activityService = activityService;
        this.analyticsService = analyticsService;
        this.notificationService = notificationService;
    }

    @Transactional(readOnly = true)
    public DashboardResponse getDashboard(String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        List<GroupSummaryResponse> groups = groupService.listGroups(email);
        List<GroupBalanceResponse> rawBalances = groups.stream()
                .flatMap(group -> expenseService.getPersonalBalancesForGroup(group.id(), email).stream())
                .sorted(Comparator.comparing(GroupBalanceResponse::amount).reversed())
                .toList();
        List<BalanceCardResponse> balances = rawBalances.stream()
                .map(balance -> new BalanceCardResponse(
                        balance.otherUserId(),
                        balance.otherUserName(),
                        balance.otherUserAvatarColor(),
                        balance.amount(),
                        balance.direction(),
                        balance.groupName()
                ))
                .toList();

        BigDecimal totalOwedToYou = balances.stream()
                .filter(balance -> balance.direction().equals("THEY_OWE_YOU"))
                .map(BalanceCardResponse::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        BigDecimal totalYouOwe = balances.stream()
                .filter(balance -> balance.direction().equals("YOU_OWE"))
                .map(BalanceCardResponse::amount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        List<Long> groupIds = groupService.getUserGroupIds(user.getId());
        List<ActivityItemResponse> recentActivity = activityService.getActivityForGroups(groupIds);
        AnalyticsResponse analytics = analyticsService.getSummary(email, 6);
        List<NotificationResponse> notifications = notificationService.getNotificationsForUser(user.getId());

        return new DashboardResponse(
                new UserSummaryResponse(user.getId(), user.getFullName(), user.getEmail(), user.getAvatarColor(), user.getCurrencyPreference()),
                totalOwedToYou,
                totalYouOwe,
                analytics.totalSpentThisMonth(),
                groups,
                balances,
                recentActivity,
                analytics,
                notifications
        );
    }
}
