package com.splitsmart.api.service;

import com.splitsmart.api.dto.expense.CreateExpenseRequest;
import com.splitsmart.api.dto.expense.ExpenseParticipantResponse;
import com.splitsmart.api.dto.expense.ExpenseResponse;
import com.splitsmart.api.dto.expense.ExpenseSplitRequest;
import com.splitsmart.api.dto.expense.SettlementRequest;
import com.splitsmart.api.dto.expense.SettlementSuggestionResponse;
import com.splitsmart.api.dto.group.GroupBalanceResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.Expense;
import com.splitsmart.api.entity.ExpenseGroup;
import com.splitsmart.api.entity.ExpenseSplit;
import com.splitsmart.api.entity.GroupMember;
import com.splitsmart.api.entity.Settlement;
import com.splitsmart.api.entity.enums.ActivityEventType;
import com.splitsmart.api.entity.enums.ExpenseCategory;
import com.splitsmart.api.entity.enums.NotificationType;
import com.splitsmart.api.entity.enums.RecurringFrequency;
import com.splitsmart.api.entity.enums.SplitType;
import com.splitsmart.api.exception.BadRequestException;
import com.splitsmart.api.exception.ResourceNotFoundException;
import com.splitsmart.api.exception.UnauthorizedException;
import com.splitsmart.api.repository.AppUserRepository;
import com.splitsmart.api.repository.ExpenseGroupRepository;
import com.splitsmart.api.repository.ExpenseRepository;
import com.splitsmart.api.repository.ExpenseSplitRepository;
import com.splitsmart.api.repository.GroupMemberRepository;
import com.splitsmart.api.repository.SettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class ExpenseService {

    private final ExpenseGroupRepository expenseGroupRepository;
    private final GroupMemberRepository groupMemberRepository;
    private final AppUserRepository appUserRepository;
    private final ExpenseRepository expenseRepository;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final SettlementRepository settlementRepository;
    private final UserContextService userContextService;
    private final BalanceEngine balanceEngine;
    private final ActivityService activityService;
    private final NotificationService notificationService;

    public ExpenseService(ExpenseGroupRepository expenseGroupRepository,
                          GroupMemberRepository groupMemberRepository,
                          AppUserRepository appUserRepository,
                          ExpenseRepository expenseRepository,
                          ExpenseSplitRepository expenseSplitRepository,
                          SettlementRepository settlementRepository,
                          UserContextService userContextService,
                          BalanceEngine balanceEngine,
                          ActivityService activityService,
                          NotificationService notificationService) {
        this.expenseGroupRepository = expenseGroupRepository;
        this.groupMemberRepository = groupMemberRepository;
        this.appUserRepository = appUserRepository;
        this.expenseRepository = expenseRepository;
        this.expenseSplitRepository = expenseSplitRepository;
        this.settlementRepository = settlementRepository;
        this.userContextService = userContextService;
        this.balanceEngine = balanceEngine;
        this.activityService = activityService;
        this.notificationService = notificationService;
    }

    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request, String email) {
        AppUser actor = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getGroupForMember(request.groupId(), actor.getId());
        AppUser paidBy = validateMember(group, request.paidByUserId());
        SplitType splitType = parseSplitType(request.splitType());
        List<SplitAllocation> allocations = buildAllocations(group, request.amount(), splitType, request.splits());

        Expense expense = new Expense();
        expense.setGroup(group);
        expense.setCreatedBy(actor);
        expense.setPaidBy(paidBy);
        expense.setTitle(request.title().trim());
        expense.setNotes(blankToNull(request.notes()));
        expense.setCategory(parseCategory(request.category()));
        expense.setSplitType(splitType);
        expense.setTotalAmount(balanceEngine.money(request.amount()));
        expense.setExpenseDate(request.expenseDate());
        expense.setRecurring(request.recurring());
        expense.setRecurringFrequency(parseRecurringFrequency(request.recurring(), request.recurringFrequency()));
        expenseRepository.save(expense);

        List<ExpenseSplit> persistedSplits = new ArrayList<>();
        for (SplitAllocation allocation : allocations) {
            ExpenseSplit split = new ExpenseSplit();
            split.setExpense(expense);
            split.setUser(allocation.user());
            split.setAmountOwed(allocation.amount());
            split.setPercentage(allocation.percentage());
            persistedSplits.add(expenseSplitRepository.save(split));
        }

        activityService.logEvent(
                group,
                actor,
                ActivityEventType.EXPENSE_ADDED,
                actor.getFullName() + " added " + expense.getTitle(),
                "Recorded " + expense.getCategory().name().toLowerCase(Locale.ROOT) + " expense of " + expense.getTotalAmount() + " " + group.getDefaultCurrency()
        );

        for (GroupMember member : groupMemberRepository.findByGroupId(group.getId())) {
            if (!member.getUser().getId().equals(actor.getId())) {
                notificationService.createNotification(
                        member.getUser(),
                        NotificationType.EXPENSE,
                        "New expense in " + group.getName(),
                        actor.getFullName() + " added " + expense.getTitle(),
                        "/groups/" + group.getId()
                );
            }
        }

        return toExpenseResponse(expense, persistedSplits);
    }

    @Transactional(readOnly = true)
    public List<ExpenseResponse> listGroupExpenses(Long groupId, String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        getGroupForMember(groupId, user.getId());
        List<Expense> expenses = expenseRepository.findByGroupIdOrderByExpenseDateDescCreatedAtDesc(groupId);
        Map<Long, List<ExpenseSplit>> splitsByExpenseId = loadSplits(expenses);
        return expenses.stream()
                .map(expense -> toExpenseResponse(expense, splitsByExpenseId.getOrDefault(expense.getId(), List.of())))
                .toList();
    }

    @Transactional(readOnly = true)
    public List<SettlementSuggestionResponse> getSettlementSuggestions(Long groupId, String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        GroupLedger ledger = buildLedger(groupId, user.getId());
        return balanceEngine.simplifyDebts(ledger.netBalances(), ledger.usersById());
    }

    @Transactional(readOnly = true)
    public List<GroupBalanceResponse> getPersonalBalancesForGroup(Long groupId, String email) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        GroupLedger ledger = buildLedger(groupId, user.getId());
        List<SettlementSuggestionResponse> suggestions = balanceEngine.simplifyDebts(ledger.netBalances(), ledger.usersById());
        return balanceEngine.toPersonalBalances(user.getId(), ledger.group().getName(), suggestions);
    }

    @Transactional(readOnly = true)
    public BigDecimal getUserNetBalanceForGroup(Long groupId, Long userId) {
        GroupLedger ledger = buildLedger(groupId, userId);
        return balanceEngine.money(ledger.netBalances().getOrDefault(userId, BigDecimal.ZERO));
    }

    @Transactional
    public void recordSettlement(SettlementRequest request, String email) {
        AppUser actor = userContextService.getRequiredUserByEmail(email);
        ExpenseGroup group = getGroupForMember(request.groupId(), actor.getId());
        AppUser fromUser = validateMember(group, request.fromUserId());
        AppUser toUser = validateMember(group, request.toUserId());
        if (fromUser.getId().equals(toUser.getId())) {
            throw new BadRequestException("Settlement must be between two different users");
        }

        Settlement settlement = new Settlement();
        settlement.setGroup(group);
        settlement.setFromUser(fromUser);
        settlement.setToUser(toUser);
        settlement.setAmount(balanceEngine.money(request.amount()));
        settlement.setNote(blankToNull(request.note()));
        settlement.setSettledAt(java.time.Instant.now());
        settlementRepository.save(settlement);

        activityService.logEvent(
                group,
                actor,
                ActivityEventType.SETTLEMENT_RECORDED,
                actor.getFullName() + " logged a settlement",
                fromUser.getFullName() + " paid " + toUser.getFullName() + " " + settlement.getAmount() + " " + group.getDefaultCurrency()
        );

        notificationService.createNotification(
                fromUser,
                NotificationType.SETTLEMENT,
                "Settlement recorded",
                "You paid " + toUser.getFullName() + " in " + group.getName(),
                "/groups/" + group.getId()
        );
        notificationService.createNotification(
                toUser,
                NotificationType.SETTLEMENT,
                "Settlement received",
                fromUser.getFullName() + " settled up in " + group.getName(),
                "/groups/" + group.getId()
        );
    }

    public ExpenseResponse toExpenseResponse(Expense expense, List<ExpenseSplit> splits) {
        List<ExpenseParticipantResponse> participants = splits.stream()
                .sorted(Comparator.comparing(split -> split.getUser().getFullName()))
                .map(split -> new ExpenseParticipantResponse(
                        split.getUser().getId(),
                        split.getUser().getFullName(),
                        split.getUser().getAvatarColor(),
                        balanceEngine.money(split.getAmountOwed()),
                        split.getPercentage() == null ? null : balanceEngine.money(split.getPercentage())
                ))
                .toList();

        return new ExpenseResponse(
                expense.getId(),
                expense.getTitle(),
                expense.getNotes(),
                expense.getCategory().name(),
                balanceEngine.money(expense.getTotalAmount()),
                expense.getExpenseDate(),
                expense.getPaidBy().getId(),
                expense.getPaidBy().getFullName(),
                expense.getSplitType().name(),
                expense.isRecurring(),
                expense.getRecurringFrequency().name(),
                expense.getCreatedAt(),
                participants
        );
    }

    private GroupLedger buildLedger(Long groupId, Long userId) {
        ExpenseGroup group = getGroupForMember(groupId, userId);
        List<GroupMember> members = groupMemberRepository.findByGroupId(groupId);
        List<Expense> expenses = expenseRepository.findByGroupIdOrderByExpenseDateDescCreatedAtDesc(groupId);
        Map<Long, List<ExpenseSplit>> splitsByExpenseId = loadSplits(expenses);
        List<Settlement> settlements = settlementRepository.findByGroupIdOrderBySettledAtDesc(groupId);
        Map<Long, BigDecimal> netBalances = balanceEngine.calculateNetBalances(members, expenses, splitsByExpenseId, settlements);
        Map<Long, AppUser> usersById = members.stream()
                .map(GroupMember::getUser)
                .collect(Collectors.toMap(AppUser::getId, Function.identity()));
        return new GroupLedger(group, netBalances, usersById);
    }

    private Map<Long, List<ExpenseSplit>> loadSplits(List<Expense> expenses) {
        if (expenses.isEmpty()) {
            return Map.of();
        }
        List<Long> expenseIds = expenses.stream().map(Expense::getId).toList();
        return expenseSplitRepository.findByExpenseIdIn(expenseIds).stream()
                .collect(Collectors.groupingBy(split -> split.getExpense().getId()));
    }

    private ExpenseGroup getGroupForMember(Long groupId, Long userId) {
        ExpenseGroup group = expenseGroupRepository.findById(groupId)
                .orElseThrow(() -> new ResourceNotFoundException("Group not found"));
        if (!groupMemberRepository.existsByGroupIdAndUserId(groupId, userId)) {
            throw new UnauthorizedException("You do not have access to this group");
        }
        return group;
    }

    private AppUser validateMember(ExpenseGroup group, Long userId) {
        GroupMember membership = groupMemberRepository.findByGroupIdAndUserId(group.getId(), userId)
                .orElseThrow(() -> new BadRequestException("User is not a member of this group"));
        return membership.getUser();
    }

    private List<SplitAllocation> buildAllocations(ExpenseGroup group,
                                                   BigDecimal totalAmount,
                                                   SplitType splitType,
                                                   List<ExpenseSplitRequest> requests) {
        List<Long> requestedUserIds = requests.stream().map(ExpenseSplitRequest::userId).toList();
        Set<Long> memberIds = groupMemberRepository.findByGroupId(group.getId()).stream()
                .map(member -> member.getUser().getId())
                .collect(Collectors.toSet());
        if (!memberIds.containsAll(requestedUserIds)) {
            throw new BadRequestException("Every split participant must belong to the group");
        }

        Map<Long, AppUser> usersById = appUserRepository.findAllById(requestedUserIds).stream()
                .collect(Collectors.toMap(AppUser::getId, Function.identity()));
        if (usersById.size() != requestedUserIds.size()) {
            throw new BadRequestException("One or more split users were not found");
        }

        BigDecimal normalizedTotal = balanceEngine.money(totalAmount);
        return switch (splitType) {
            case EQUAL -> buildEqualAllocations(normalizedTotal, requests, usersById);
            case EXACT -> buildExactAllocations(normalizedTotal, requests, usersById);
            case PERCENTAGE -> buildPercentageAllocations(normalizedTotal, requests, usersById);
        };
    }

    private List<SplitAllocation> buildEqualAllocations(BigDecimal totalAmount,
                                                        List<ExpenseSplitRequest> requests,
                                                        Map<Long, AppUser> usersById) {
        BigDecimal baseAmount = totalAmount.divide(BigDecimal.valueOf(requests.size()), 2, RoundingMode.DOWN);
        BigDecimal allocated = baseAmount.multiply(BigDecimal.valueOf(requests.size()));
        BigDecimal remainder = totalAmount.subtract(allocated);
        List<SplitAllocation> allocations = new ArrayList<>();
        for (int index = 0; index < requests.size(); index++) {
            ExpenseSplitRequest request = requests.get(index);
            BigDecimal amount = index == requests.size() - 1 ? baseAmount.add(remainder) : baseAmount;
            BigDecimal percentage = amount.multiply(new BigDecimal("100")).divide(totalAmount, 2, RoundingMode.HALF_UP);
            allocations.add(new SplitAllocation(usersById.get(request.userId()), amount, percentage));
        }
        return allocations;
    }

    private List<SplitAllocation> buildExactAllocations(BigDecimal totalAmount,
                                                        List<ExpenseSplitRequest> requests,
                                                        Map<Long, AppUser> usersById) {
        for (ExpenseSplitRequest request : requests) {
            if (request.amount() == null) {
                throw new BadRequestException("Each exact split must include an amount");
            }
        }
        BigDecimal sum = requests.stream()
                .map(ExpenseSplitRequest::amount)
                .map(balanceEngine::money)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        if (sum.compareTo(totalAmount) != 0) {
            throw new BadRequestException("Exact split amounts must add up to the expense total");
        }
        return requests.stream()
                .map(request -> {
                    BigDecimal amount = balanceEngine.money(request.amount());
                    BigDecimal percentage = amount.multiply(new BigDecimal("100")).divide(totalAmount, 2, RoundingMode.HALF_UP);
                    return new SplitAllocation(usersById.get(request.userId()), amount, percentage);
                })
                .toList();
    }

    private List<SplitAllocation> buildPercentageAllocations(BigDecimal totalAmount,
                                                             List<ExpenseSplitRequest> requests,
                                                             Map<Long, AppUser> usersById) {
        BigDecimal totalPercentage = requests.stream()
                .map(request -> request.percentage() == null ? BigDecimal.ZERO : request.percentage())
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);
        if (totalPercentage.compareTo(new BigDecimal("100.00")) != 0) {
            throw new BadRequestException("Percentage splits must total 100");
        }

        List<SplitAllocation> allocations = new ArrayList<>();
        BigDecimal allocatedAmount = BigDecimal.ZERO;
        for (int index = 0; index < requests.size(); index++) {
            ExpenseSplitRequest request = requests.get(index);
            if (request.percentage() == null) {
                throw new BadRequestException("Each percentage split must include a percentage");
            }
            BigDecimal amount;
            if (index == requests.size() - 1) {
                amount = totalAmount.subtract(allocatedAmount);
            } else {
                amount = totalAmount.multiply(request.percentage())
                        .divide(new BigDecimal("100"), 2, RoundingMode.DOWN);
                allocatedAmount = allocatedAmount.add(amount);
            }
            allocations.add(new SplitAllocation(
                    usersById.get(request.userId()),
                    balanceEngine.money(amount),
                    request.percentage().setScale(2, RoundingMode.HALF_UP)
            ));
        }
        return allocations;
    }

    private SplitType parseSplitType(String splitType) {
        try {
            return SplitType.valueOf(splitType.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Unsupported split type");
        }
    }

    private ExpenseCategory parseCategory(String category) {
        try {
            return ExpenseCategory.valueOf(category.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Unsupported expense category");
        }
    }

    private RecurringFrequency parseRecurringFrequency(boolean recurring, String frequency) {
        if (!recurring) {
            return RecurringFrequency.NONE;
        }
        if (frequency == null || frequency.isBlank()) {
            return RecurringFrequency.MONTHLY;
        }
        try {
            return RecurringFrequency.valueOf(frequency.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new BadRequestException("Unsupported recurring frequency");
        }
    }

    private String blankToNull(String value) {
        return value == null || value.isBlank() ? null : value.trim();
    }

    private record SplitAllocation(AppUser user, BigDecimal amount, BigDecimal percentage) {
    }

    private record GroupLedger(ExpenseGroup group, Map<Long, BigDecimal> netBalances, Map<Long, AppUser> usersById) {
    }
}

