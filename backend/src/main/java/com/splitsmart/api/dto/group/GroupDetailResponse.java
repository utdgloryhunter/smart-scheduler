package com.splitsmart.api.dto.group;

import com.splitsmart.api.dto.dashboard.ActivityItemResponse;
import com.splitsmart.api.dto.expense.ExpenseResponse;
import com.splitsmart.api.dto.expense.SettlementSuggestionResponse;

import java.util.List;

public record GroupDetailResponse(
        Long id,
        String name,
        String description,
        String defaultCurrency,
        String inviteCode,
        String currentUserRole,
        List<GroupMemberResponse> members,
        List<GroupBalanceResponse> balances,
        List<ExpenseResponse> expenses,
        List<SettlementSuggestionResponse> settlementSuggestions,
        List<ActivityItemResponse> activity
) {
}
