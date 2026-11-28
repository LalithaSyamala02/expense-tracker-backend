package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.dto.request.ExpenseRequest;
import com.household.expense_tracker.dto.response.ExpenseResponse;

import com.household.expense_tracker.entity.ExpenseCategory;
import org.springframework.data.domain.Page;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

public interface ExpenseService {
    ExpenseResponse createExpense(ExpenseRequest request);
    Page<ExpenseResponse> getAllExpenses(int page, int size, String sortBy, String direction, ExpenseCategory category, LocalDate startDate, LocalDate endDate,
                                         BigDecimal minAmount, BigDecimal maxAmount);
    ExpenseResponse getExpenseById(Long id);
    ExpenseResponse updateExpense(Long id, ExpenseRequest request);
    ExpenseResponse deleteExpense(Long id);
}
