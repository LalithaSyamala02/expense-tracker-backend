package com.household.expense_tracker.repository;

import com.household.expense_tracker.entity.Expense;
import com.household.expense_tracker.entity.ExpenseCategory;
import com.household.expense_tracker.entity.User;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseSpecification {

    public static Specification<Expense> hasUser(User user) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.equal(root.get("user"), user);

    }

    public static Specification<Expense> hasCategory(ExpenseCategory category) {

        return (root, query, cb) ->
                cb.equal(root.get("expenseCategory"), category);

    }

    public static Specification<Expense> hasAmountBetween(BigDecimal min,BigDecimal max) {

        return (root, query, cb) ->
                cb.between(root.get("amount"), min, max);

    }
    public static Specification<Expense> hasAmountGreaterThanOrEqualTo(BigDecimal minAmount) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("amount"),
                        minAmount
                );
    }
    public static Specification<Expense> hasAmountLessThanOrEqualTo(BigDecimal maxAmount) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("amount"),
                        maxAmount
                );
    }

    public static Specification<Expense> hasDateBetween(LocalDate start,LocalDate end) {

        return (root, query, cb) ->
                cb.between(root.get("expenseDate"), start, end);

    }
    public static Specification<Expense> hasDateAfter(LocalDate startDate) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.greaterThanOrEqualTo(
                        root.get("expenseDate"),
                        startDate
                );
    }
    public static Specification<Expense> hasDateBefore(LocalDate endDate) {

        return (root, query, criteriaBuilder) ->
                criteriaBuilder.lessThanOrEqualTo(
                        root.get("expenseDate"),
                        endDate
                );
    }
}
