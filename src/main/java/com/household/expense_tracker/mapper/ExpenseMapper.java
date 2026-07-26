package com.household.expense_tracker.mapper;

import com.household.expense_tracker.dto.response.ExpenseResponse;
import com.household.expense_tracker.entity.Expense;

public class ExpenseMapper {

    public static ExpenseResponse toResponse(Expense expense) {

        ExpenseResponse response = new ExpenseResponse();

        response.setId(expense.getId());
        response.setAmount(expense.getAmount());
        response.setCategory(expense.getExpenseCategory());
        response.setDescription(expense.getDescription());
        response.setExpenseDate(expense.getExpenseDate());
        response.setUsername(expense.getUser().getFullname());

        return response;
    }
}