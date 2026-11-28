package com.household.expense_tracker.event;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

public class ExpenseEvent {

    private UUID eventId;
    private Long expenseId;
    private Long userId;
    private BigDecimal amount;
    private String category;
    private LocalDateTime occurredAt;
    private String eventType;
    private BigDecimal oldAmount;
    private String oldCategory;
    private LocalDate oldDate;
    private LocalDate expenseDate;
    private String description;
    private String oldDescription;

    public String getEventType() {
        return eventType;
    }

    public void setEventType(String eventType) {
        this.eventType = eventType;
    }

    public ExpenseEvent() {
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOldDescription() {
        return oldDescription;
    }

    public void setOldDescription(String oldDescription) {
        this.oldDescription = oldDescription;
    }

    public ExpenseEvent(
            UUID eventId,
            Long expenseId,
            Long userId,
            BigDecimal amount,
            String category,
            LocalDateTime occurredAt,
            String eventType,
            BigDecimal oldAmount,
            String oldCategory,
            LocalDate oldDate,
            LocalDate expenseDate,
            String oldDescription,
            String description) {
        this.eventId = eventId;
        this.expenseId = expenseId;
        this.userId = userId;
        this.amount = amount;
        this.category = category;
        this.occurredAt = occurredAt;
        this.eventType = eventType;
        this.oldAmount = oldAmount;
        this.oldCategory = oldCategory;
        this.oldDate = oldDate;
        this.expenseDate = expenseDate;
        this.oldDescription = oldDescription;
        this.description = description;
    }

    public BigDecimal getOldAmount() {
        return oldAmount;
    }

    public void setOldAmount(BigDecimal oldAmount) {
        this.oldAmount = oldAmount;
    }

    public String getOldCategory() {
        return oldCategory;
    }

    public void setOldCategory(String oldCategory) {
        this.oldCategory = oldCategory;
    }

    public LocalDate getOldDate() {
        return oldDate;
    }

    public void setOldDate(LocalDate oldDate) {
        this.oldDate = oldDate;
    }

    public LocalDate getExpenseDate() {
        return expenseDate;
    }

    public void setExpenseDate(LocalDate expenseDate) {
        this.expenseDate = expenseDate;
    }

    public UUID getEventId() {
        return eventId;
    }

    public void setEventId(UUID eventId) {
        this.eventId = eventId;
    }

    public Long getExpenseId() {
        return expenseId;
    }

    public void setExpenseId(Long expenseId) {
        this.expenseId = expenseId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public LocalDateTime getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(LocalDateTime occurredAt) {
        this.occurredAt = occurredAt;
    }
}
