package com.household.expense_tracker.service.impl;

import com.fasterxml.jackson.core.JsonProcessingException;

import com.household.expense_tracker.event.ExpenseEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpenseEventConsumer {

    private final ObjectMapper objectMapper;
    public ExpenseEventConsumer(ObjectMapper objectMapper) {
        this.objectMapper = objectMapper;
    }

    @KafkaListener(topics = "expense-events-json",groupId = "expense-tracker-group")
    public void consumeExpenseCreatedEvent(String message) throws JsonProcessingException {

        System.out.println("Received Expense Created Event!");

        ExpenseEvent event = objectMapper.readValue(message, ExpenseEvent.class);

        System.out.println("Event ID: " + event.getEventId());
        System.out.println("Expense ID: " + event.getExpenseId());
        System.out.println("User ID: " + event.getUserId());
        System.out.println("Amount: " + event.getAmount());
        System.out.println("Category: " + event.getCategory());
        System.out.println("Occurred At: " + event.getOccurredAt());
    }
}
