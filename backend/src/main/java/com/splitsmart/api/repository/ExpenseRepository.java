package com.splitsmart.api.repository;

import com.splitsmart.api.entity.Expense;
import com.splitsmart.api.entity.ExpenseGroup;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {

    List<Expense> findByGroupIdOrderByExpenseDateDescCreatedAtDesc(Long groupId);

    List<Expense> findByGroupInOrderByExpenseDateDescCreatedAtDesc(List<ExpenseGroup> groups);

    List<Expense> findByExpenseDateBetween(LocalDate startDate, LocalDate endDate);
}
