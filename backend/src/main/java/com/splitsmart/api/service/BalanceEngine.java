package com.splitsmart.api.service;

import com.splitsmart.api.dto.expense.SettlementSuggestionResponse;
import com.splitsmart.api.dto.group.GroupBalanceResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.Expense;
import com.splitsmart.api.entity.ExpenseSplit;
import com.splitsmart.api.entity.GroupMember;
import com.splitsmart.api.entity.Settlement;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class BalanceEngine {

    public Map<Long, BigDecimal> calculateNetBalances(List<GroupMember> members,
                                                      List<Expense> expenses,
                                                      Map<Long, List<ExpenseSplit>> splitsByExpenseId,
                                                      List<Settlement> settlements) {
        Map<Long, BigDecimal> balances = new HashMap<>();
        for (GroupMember member : members) {
            balances.put(member.getUser().getId(), BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }

        for (Expense expense : expenses) {
            balances.merge(expense.getPaidBy().getId(), money(expense.getTotalAmount()), BigDecimal::add);
            for (ExpenseSplit split : splitsByExpenseId.getOrDefault(expense.getId(), List.of())) {
                balances.merge(split.getUser().getId(), money(split.getAmountOwed()).negate(), BigDecimal::add);
            }
        }

        for (Settlement settlement : settlements) {
            balances.merge(settlement.getFromUser().getId(), money(settlement.getAmount()), BigDecimal::add);
            balances.merge(settlement.getToUser().getId(), money(settlement.getAmount()).negate(), BigDecimal::add);
        }

        return balances;
    }

    public List<SettlementSuggestionResponse> simplifyDebts(Map<Long, BigDecimal> balances, Map<Long, AppUser> usersById) {
        List<BalanceNode> debtors = new ArrayList<>();
        List<BalanceNode> creditors = new ArrayList<>();

        for (Map.Entry<Long, BigDecimal> entry : balances.entrySet()) {
            BigDecimal value = money(entry.getValue());
            if (value.compareTo(new BigDecimal("0.01")) >= 0) {
                creditors.add(new BalanceNode(entry.getKey(), value));
            } else if (value.compareTo(new BigDecimal("-0.01")) <= 0) {
                debtors.add(new BalanceNode(entry.getKey(), value.abs()));
            }
        }

        debtors.sort(Comparator.comparing(BalanceNode::amount).reversed());
        creditors.sort(Comparator.comparing(BalanceNode::amount).reversed());

        List<SettlementSuggestionResponse> suggestions = new ArrayList<>();
        int debtorIndex = 0;
        int creditorIndex = 0;
        while (debtorIndex < debtors.size() && creditorIndex < creditors.size()) {
            BalanceNode debtor = debtors.get(debtorIndex);
            BalanceNode creditor = creditors.get(creditorIndex);
            BigDecimal transfer = debtor.amount.min(creditor.amount).setScale(2, RoundingMode.HALF_UP);
            if (transfer.compareTo(BigDecimal.ZERO) > 0) {
                AppUser from = usersById.get(debtor.userId);
                AppUser to = usersById.get(creditor.userId);
                suggestions.add(new SettlementSuggestionResponse(
                        from.getId(),
                        from.getFullName(),
                        from.getAvatarColor(),
                        to.getId(),
                        to.getFullName(),
                        to.getAvatarColor(),
                        transfer
                ));
            }

            debtor.amount = debtor.amount.subtract(transfer);
            creditor.amount = creditor.amount.subtract(transfer);
            if (debtor.amount.compareTo(new BigDecimal("0.01")) < 0) {
                debtorIndex++;
            }
            if (creditor.amount.compareTo(new BigDecimal("0.01")) < 0) {
                creditorIndex++;
            }
        }

        return suggestions;
    }

    public List<GroupBalanceResponse> toPersonalBalances(Long currentUserId,
                                                         String groupName,
                                                         List<SettlementSuggestionResponse> suggestions) {
        List<GroupBalanceResponse> balances = new ArrayList<>();
        for (SettlementSuggestionResponse suggestion : suggestions) {
            if (suggestion.fromUserId().equals(currentUserId)) {
                balances.add(new GroupBalanceResponse(
                        suggestion.toUserId(),
                        suggestion.toUserName(),
                        suggestion.toUserAvatarColor(),
                        suggestion.amount(),
                        "YOU_OWE",
                        groupName
                ));
            } else if (suggestion.toUserId().equals(currentUserId)) {
                balances.add(new GroupBalanceResponse(
                        suggestion.fromUserId(),
                        suggestion.fromUserName(),
                        suggestion.fromUserAvatarColor(),
                        suggestion.amount(),
                        "THEY_OWE_YOU",
                        groupName
                ));
            }
        }
        balances.sort(Comparator.comparing(GroupBalanceResponse::amount).reversed());
        return balances;
    }

    public BigDecimal money(BigDecimal value) {
        return value.setScale(2, RoundingMode.HALF_UP);
    }

    private static final class BalanceNode {
        private final Long userId;
        private BigDecimal amount;

        private BalanceNode(Long userId, BigDecimal amount) {
            this.userId = userId;
            this.amount = amount;
        }

        private BigDecimal amount() {
            return amount;
        }
    }
}
