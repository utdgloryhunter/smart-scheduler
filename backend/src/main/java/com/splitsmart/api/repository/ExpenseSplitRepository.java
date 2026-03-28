package com.splitsmart.api.repository;

import com.splitsmart.api.entity.ExpenseSplit;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ExpenseSplitRepository extends JpaRepository<ExpenseSplit, Long> {

    List<ExpenseSplit> findByExpenseIdIn(List<Long> expenseIds);

    List<ExpenseSplit> findByUserId(Long userId);

    List<ExpenseSplit> findByExpenseId(Long expenseId);
}
