package com.household.expense_tracker.controller;

import com.household.expense_tracker.dto.request.ExpenseRequest;
import com.household.expense_tracker.dto.response.ExpenseResponse;
import com.household.expense_tracker.entity.ExpenseCategory;
import com.household.expense_tracker.service.impl.ExpenseService;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Sort;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;


@RestController
@RequestMapping("/expenses")
public class ExpenseController {

    private static final Logger logger = LoggerFactory.getLogger(ExpenseController.class);
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping
    public ResponseEntity<ExpenseResponse> createExpense(@RequestBody ExpenseRequest request){
        logger.info("Inside createExpense service");
        ExpenseResponse expense =  expenseService.createExpense(request);
        return ResponseEntity.status(201).body(expense);
    }

    @GetMapping
    public Page<ExpenseResponse> getAllExpenses(@RequestParam(defaultValue = "0") int page,
                                                @RequestParam(defaultValue = "10") int size,
                                                @RequestParam(defaultValue = "expenseDate")String sortBy,
                                                @RequestParam(defaultValue = "asc")String direction,
                                                @RequestParam(required = false) ExpenseCategory category,
                                                @RequestParam(required = false) LocalDate startDate,
                                                @RequestParam(required = false) LocalDate endDate,
                                                @RequestParam(required = false) BigDecimal minAmount,
                                                @RequestParam(required = false) BigDecimal maxAmount){
        logger.info("Inside getAllExpenses service");
            return expenseService.getAllExpenses(page,size,sortBy,direction,category,startDate,endDate,
                    minAmount,maxAmount);
    }

    @GetMapping("/{id}")
    public ExpenseResponse getExpenseById(@PathVariable Long id) {
        logger.info("Inside getExpenseById service: "+id);
        return  expenseService.getExpenseById(id);
    }

    @PutMapping("/{id}")
    public ExpenseResponse updateExpense(@PathVariable Long id,@RequestBody ExpenseRequest request){
        logger.info("Inside updateExpense service: "+id);
        return expenseService.updateExpense(id, request);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long id){
        logger.info("Inside deleteExpense service: "+id);
        expenseService.deleteExpense(id);
        return ResponseEntity.noContent().build();
    }
}
