package com.splitsmart.api.dto.expense;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record ExpenseResponse(
        Long id,
        String title,
        String notes,
        String category,
        BigDecimal totalAmount,
        LocalDate expenseDate,
        Long paidByUserId,
        String paidByName,
        String splitType,
        boolean recurring,
        String recurringFrequency,
        Instant createdAt,
        List<ExpenseParticipantResponse> splits
) {
}
