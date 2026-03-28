package com.splitsmart.api.controller;

import com.splitsmart.api.dto.expense.CreateExpenseRequest;
import com.splitsmart.api.dto.expense.ExpenseResponse;
import com.splitsmart.api.dto.expense.SettlementRequest;
import com.splitsmart.api.dto.expense.SettlementSuggestionResponse;
import com.splitsmart.api.service.ExpenseService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/v1/expenses")
public class ExpenseController {

    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ExpenseResponse createExpense(@Valid @RequestBody CreateExpenseRequest request,
                                         @AuthenticationPrincipal UserDetails principal) {
        return expenseService.createExpense(request, principal.getUsername());
    }

    @GetMapping("/groups/{groupId}")
    public List<ExpenseResponse> listExpenses(@PathVariable Long groupId,
                                              @AuthenticationPrincipal UserDetails principal) {
        return expenseService.listGroupExpenses(groupId, principal.getUsername());
    }

    @GetMapping("/groups/{groupId}/settlement-suggestions")
    public List<SettlementSuggestionResponse> getSuggestions(@PathVariable Long groupId,
                                                             @AuthenticationPrincipal UserDetails principal) {
        return expenseService.getSettlementSuggestions(groupId, principal.getUsername());
    }

    @PostMapping("/settlements")
    @ResponseStatus(HttpStatus.CREATED)
    public void recordSettlement(@Valid @RequestBody SettlementRequest request,
                                 @AuthenticationPrincipal UserDetails principal) {
        expenseService.recordSettlement(request, principal.getUsername());
    }
}
