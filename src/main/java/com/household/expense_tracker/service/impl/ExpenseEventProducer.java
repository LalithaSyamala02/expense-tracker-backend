package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.event.ExpenseEvent;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

@Service
public class ExpenseEventProducer {

    private static final String TOPIC = "expense-events-json";

    private final KafkaTemplate<String, ExpenseEvent> kafkaTemplate;

    public ExpenseEventProducer(
            KafkaTemplate<String, ExpenseEvent> kafkaTemplate) {
        this.kafkaTemplate = kafkaTemplate;
    }

    public void publishExpenseCreatedEvent(ExpenseEvent event) {
        kafkaTemplate.send(TOPIC, event.getUserId().toString(), event);
    }
}