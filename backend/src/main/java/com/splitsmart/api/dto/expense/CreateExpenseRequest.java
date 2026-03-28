package com.splitsmart.api.dto.expense;

import jakarta.validation.Valid;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public record CreateExpenseRequest(
        @NotNull Long groupId,
        @NotBlank @Size(max = 120) String title,
        @Size(max = 500) String notes,
        @NotBlank String category,
        @NotNull @DecimalMin("0.01") BigDecimal amount,
        @NotNull LocalDate expenseDate,
        @NotNull Long paidByUserId,
        @NotBlank String splitType,
        boolean recurring,
        String recurringFrequency,
        @NotEmpty List<@Valid ExpenseSplitRequest> splits
) {
}
