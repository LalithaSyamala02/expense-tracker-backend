package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.dto.request.ExpenseRequest;
import com.household.expense_tracker.dto.response.ExpenseResponse;
import com.household.expense_tracker.entity.Expense;
import com.household.expense_tracker.entity.ExpenseCategory;
import com.household.expense_tracker.entity.User;
import com.household.expense_tracker.event.ExpenseEvent;
import com.household.expense_tracker.exception.ResourceNotFoundException;
import com.household.expense_tracker.mapper.ExpenseMapper;
import com.household.expense_tracker.repository.ExpenseRepository;
import com.household.expense_tracker.repository.ExpenseSpecification;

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
import java.util.UUID;

import org.springframework.transaction.annotation.Transactional;

import static com.household.expense_tracker.repository.ExpenseSpecification.hasDateAfter;
import static com.household.expense_tracker.repository.ExpenseSpecification.hasDateBefore;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final ExpenseEventProducer expenseEventProducer;
    private final OutboxService outboxService;

    public ExpenseServiceImpl(ExpenseRepository expenseRepository, ExpenseEventProducer expenseEventProducer, OutboxService outboxService) {
        this.expenseRepository = expenseRepository;
        this.expenseEventProducer = expenseEventProducer;
        this.outboxService = outboxService;
    }

    @Transactional
    public ExpenseResponse createExpense(ExpenseRequest request){
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = new Expense();

        expense.setAmount(request.getAmount());
        expense.setExpenseCategory(request.getCategory());
        expense.setDescription(request.getDescription());
        expense.setExpenseDate(request.getExpenseDate());

        expense.setUser(user);
        Expense savedExpense = expenseRepository.save(expense);

        // Create the Kafka event
        ExpenseEvent event = new ExpenseEvent(
                UUID.randomUUID(),
                savedExpense.getId(),
                user.getId(),
                savedExpense.getAmount(),
                savedExpense.getExpenseCategory().toString(),
                LocalDateTime.now(),
                "ExpenseCreatedEvent",
                null,
                null,
                null,
                savedExpense.getExpenseDate(),
                null,
                savedExpense.getDescription()
        );

        // save in outbox table to publish using userId as the Kafka message key later
        outboxService.saveEvent(event);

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
    @Transactional
    public ExpenseResponse updateExpense(Long id, ExpenseRequest request) {

        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = expenseRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Expense not found")
        );
        if(!expense.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("Access Denied");
        }

        //save old values before updation in db
        BigDecimal oldAmount = expense.getAmount();
        String oldCategory = expense.getExpenseCategory().toString();
        LocalDate oldDate = expense.getExpenseDate();
        String oldDescription = expense.getDescription();

        expense.setAmount(request.getAmount());
        expense.setExpenseDate(request.getExpenseDate());
        expense.setDescription(request.getDescription());
        expense.setExpenseCategory(request.getCategory());

        Expense updatedExpense = expenseRepository.save(expense);
        // Create the Kafka event
        ExpenseEvent event = new ExpenseEvent(
                UUID.randomUUID(),
                updatedExpense.getId(),
                user.getId(),
                updatedExpense.getAmount(),
                updatedExpense.getExpenseCategory().toString(),
                LocalDateTime.now(),
                "ExpenseUpdatedEvent",
                oldAmount,
                oldCategory,
                oldDate,
                updatedExpense.getExpenseDate(),
                oldDescription,
                expense.getDescription()
        );

        // save in outbox table to publish using userId as the Kafka message key later
        outboxService.saveEvent(event);

        return ExpenseMapper.toResponse(expense);
    }

    @Override
    @Transactional
    public ExpenseResponse deleteExpense(Long id) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        User user = (User) authentication.getPrincipal();

        Expense expense = expenseRepository.findById(id).orElseThrow(()->
                new ResourceNotFoundException("Expense not found"));
        if(!expense.getUser().getId().equals(user.getId())){
            throw new AccessDeniedException("Access Denied");
        }

        // Capture old details before deletion
        BigDecimal oldAmount = expense.getAmount();
        String oldCategory = expense.getExpenseCategory().toString();
        LocalDate oldDate = expense.getExpenseDate();
        String oldDescription = expense.getDescription();

        // Delete expense
        expenseRepository.delete(expense);

        // Create delete event
        ExpenseEvent event = new ExpenseEvent(
                UUID.randomUUID(),
                expense.getId(),
                user.getId(),
                null,                       // amount
                null,                       // category
                LocalDateTime.now(),        // occurredAt
                "ExpenseDeletedEvent",          // eventType
                oldAmount,                  // oldAmount
                oldCategory,                // oldCategory
                oldDate,                    // oldDate
                null,                       // expenseDate
                oldDescription,             // oldDescription
                null                        // description
        );

        outboxService.saveEvent(event);
        return ExpenseMapper.toResponse(expense);
    }


}
