package com.splitsmart.api.service;

import com.splitsmart.api.dto.analytics.AnalyticsResponse;
import com.splitsmart.api.dto.analytics.CategorySpendResponse;
import com.splitsmart.api.dto.analytics.MonthlyTrendResponse;
import com.splitsmart.api.entity.AppUser;
import com.splitsmart.api.entity.ExpenseSplit;
import com.splitsmart.api.entity.Settlement;
import com.splitsmart.api.repository.ExpenseSplitRepository;
import com.splitsmart.api.repository.SettlementRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Instant;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

@Service
public class AnalyticsService {

    private final UserContextService userContextService;
    private final GroupService groupService;
    private final ExpenseSplitRepository expenseSplitRepository;
    private final SettlementRepository settlementRepository;

    public AnalyticsService(UserContextService userContextService,
                            GroupService groupService,
                            ExpenseSplitRepository expenseSplitRepository,
                            SettlementRepository settlementRepository) {
        this.userContextService = userContextService;
        this.groupService = groupService;
        this.expenseSplitRepository = expenseSplitRepository;
        this.settlementRepository = settlementRepository;
    }

    @Transactional(readOnly = true)
    public AnalyticsResponse getSummary(String email, int months) {
        AppUser user = userContextService.getRequiredUserByEmail(email);
        List<Long> groupIds = groupService.getUserGroupIds(user.getId());
        if (groupIds.isEmpty()) {
            return new AnalyticsResponse(BigDecimal.ZERO, BigDecimal.ZERO, List.of(), List.of());
        }

        List<ExpenseSplit> userSplits = expenseSplitRepository.findByUserId(user.getId()).stream()
                .filter(split -> groupIds.contains(split.getExpense().getGroup().getId()))
                .toList();

        LocalDate now = LocalDate.now();
        YearMonth currentMonth = YearMonth.from(now);
        BigDecimal totalSpentThisMonth = userSplits.stream()
                .filter(split -> YearMonth.from(split.getExpense().getExpenseDate()).equals(currentMonth))
                .map(ExpenseSplit::getAmountOwed)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        Map<String, BigDecimal> categoryTotals = new LinkedHashMap<>();
        for (ExpenseSplit split : userSplits) {
            if (YearMonth.from(split.getExpense().getExpenseDate()).equals(currentMonth)) {
                categoryTotals.merge(split.getExpense().getCategory().name(), split.getAmountOwed(), BigDecimal::add);
            }
        }

        List<CategorySpendResponse> categoryBreakdown = new ArrayList<>();
        for (Map.Entry<String, BigDecimal> entry : categoryTotals.entrySet()) {
            double percentage = totalSpentThisMonth.compareTo(BigDecimal.ZERO) == 0
                    ? 0.0
                    : entry.getValue().multiply(new BigDecimal("100"))
                    .divide(totalSpentThisMonth, 2, RoundingMode.HALF_UP)
                    .doubleValue();
            categoryBreakdown.add(new CategorySpendResponse(entry.getKey(), entry.getValue().setScale(2, RoundingMode.HALF_UP), percentage));
        }
        categoryBreakdown.sort(Comparator.comparing(CategorySpendResponse::amount).reversed());

        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM yyyy", Locale.ENGLISH);
        Map<YearMonth, BigDecimal> monthlyTotals = new LinkedHashMap<>();
        for (int offset = months - 1; offset >= 0; offset--) {
            YearMonth bucket = currentMonth.minusMonths(offset);
            monthlyTotals.put(bucket, BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP));
        }
        for (ExpenseSplit split : userSplits) {
            YearMonth bucket = YearMonth.from(split.getExpense().getExpenseDate());
            if (monthlyTotals.containsKey(bucket)) {
                monthlyTotals.put(bucket, monthlyTotals.get(bucket).add(split.getAmountOwed()).setScale(2, RoundingMode.HALF_UP));
            }
        }
        List<MonthlyTrendResponse> monthlyTrend = monthlyTotals.entrySet().stream()
                .map(entry -> new MonthlyTrendResponse(entry.getKey().format(formatter), entry.getValue()))
                .toList();

        Instant startOfMonth = currentMonth.atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        Instant endOfMonth = currentMonth.plusMonths(1).atDay(1).atStartOfDay(ZoneId.systemDefault()).toInstant();
        BigDecimal settledThisMonth = settlementRepository.findByFromUserIdOrToUserId(user.getId(), user.getId()).stream()
                .filter(settlement -> !settlement.getSettledAt().isBefore(startOfMonth) && settlement.getSettledAt().isBefore(endOfMonth))
                .map(Settlement::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .setScale(2, RoundingMode.HALF_UP);

        return new AnalyticsResponse(totalSpentThisMonth, settledThisMonth, categoryBreakdown, monthlyTrend);
    }
}
