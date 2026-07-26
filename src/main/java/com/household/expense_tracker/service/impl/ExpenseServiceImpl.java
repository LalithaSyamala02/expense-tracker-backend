package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.dto.request.ExpenseRequest;
import com.household.expense_tracker.dto.response.ExpenseResponse;
import com.household.expense_tracker.entity.Expense;
import com.household.expense_tracker.entity.ExpenseCategory;
import com.household.expense_tracker.entity.User;
import com.household.expense_tracker.exception.ResourceNotFoundException;
import com.household.expense_tracker.mapper.ExpenseMapper;
import com.household.expense_tracker.repository.ExpenseRepository;
import com.household.expense_tracker.repository.ExpenseSpecification;
import jakarta.persistence.Access;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;


import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static com.household.expense_tracker.repository.ExpenseSpecification.hasDateAfter;
import static com.household.expense_tracker.repository.ExpenseSpecification.hasDateBefore;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public ExpenseResponse createExpense(ExpenseRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = new Expense();

        expense.setAmount(request.getAmount());
        expense.setExpenseCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());

        expense.setUser(user);
        expenseRepository.save(expense);

        return ExpenseMapper.toResponse(expense);
    }

    @Override
    public Page<ExpenseResponse> getAllExpenses(int page, int size, String sortBy, String direction,
                                                ExpenseCategory category, LocalDate startDate, LocalDate endDate,
                                                BigDecimal minAmount,BigDecimal maxAmount) {
        Sort sort = direction.equals("asc")?
                Sort.by(sortBy).ascending():
                Sort.by(sortBy).descending();

        Pageable pageable = PageRequest.of(page, size, sort);
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Specification<Expense> spec = Specification.where( ExpenseSpecification.hasUser(user));

        if(category != null){
            spec = spec.and(ExpenseSpecification.hasCategory(category));
        }

        if(startDate != null && endDate != null){
            spec = spec.and(ExpenseSpecification.hasDateBetween(startDate,endDate));
        }
        if (startDate != null) {
            spec = spec.and(hasDateAfter(startDate));
        }

        if (endDate != null) {
            spec = spec.and(hasDateBefore(endDate));
        }

        if(minAmount != null && maxAmount != null){
            spec = spec.and(ExpenseSpecification.hasAmountBetween(minAmount,maxAmount));
        }

        if (minAmount != null) {
            spec = spec.and(
                    ExpenseSpecification.hasAmountGreaterThanOrEqualTo(minAmount));
        }

        if (maxAmount != null) {
            spec = spec.and(
                    ExpenseSpecification.hasAmountLessThanOrEqualTo(maxAmount));
        }

        Page<Expense> expenseList = expenseRepository.findAll(spec, pageable);
        return expenseList.map(ExpenseMapper::toResponse);

        //without lambdas
        //Page<Expense> expenseList = expenseRepository.findByUser(user,pageable);
//        List<ExpenseResponse> responses = new ArrayList<>();
//
//        for (Expense expense : expenseList) {
//            responses.add(ExpenseMapper.toResponse(expense));
//        }


        // using Lambdas
//        return expenseRepository.findByUser(user)
//                .stream()
//                .map(ExpenseMapper::toResponse)
//                .toList();
    }

    @Override
    public ExpenseResponse getExpenseById(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = expenseRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Expense not found"));

        if(!expense.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("Access Denied");
        }
        return ExpenseMapper.toResponse(expense);
    }

    @Override
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = expenseRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Expense not found")
        );
        if(!expense.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("Access Denied");
        }

        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setExpenseCategory(request.getCategory());

        expenseRepository.save(expense);
        return ExpenseMapper.toResponse(expense);
    }

    @Override
    public void deleteExpense(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = expenseRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Expense not found"));
        if(!expense.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("Access Denied");
        }
        expenseRepository.deleteById(id);
    }


}
