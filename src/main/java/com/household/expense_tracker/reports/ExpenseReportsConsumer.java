package com.household.expense_tracker.reports;

import com.household.expense_tracker.event.ExpenseEvent;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpenseReportsConsumer {

    private final ObjectMapper objectMapper;
    private final ExpenseReportService expenseReportService;

    public ExpenseReportsConsumer(ObjectMapper objectMapper, ExpenseReportService expenceReportService) {
        this.objectMapper = objectMapper;
        this.expenseReportService = expenceReportService;
    }

    @KafkaListener(topics = "expense-events-json", groupId = "reports-group")
    public void consumeExpenseCreatedEvent(String message) throws Exception {

        ExpenseEvent event = objectMapper.readValue(message, ExpenseEvent.class);

        switch (event.getEventType()) {
            case "ExpenseCreatedEvent":
                expenseReportService.updateExpenseReport(event);
                break;

            case "ExpenseUpdatedEvent":
                expenseReportService.handleExpenseUpdated(event);
                break;

            case "ExpenseDeletedEvent":
                expenseReportService.handleExpenseDeleted(event);

            default:
                System.out.println("Unknown event type: " + event.getEventType());

                System.out.println("Expense report updated successfully for Expense ID: " + event.getExpenseId());
        }
    }
}
