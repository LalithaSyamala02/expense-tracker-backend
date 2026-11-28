package com.household.expense_tracker.notification;

import com.household.expense_tracker.entity.User;
import com.household.expense_tracker.event.ExpenseEvent;
import com.household.expense_tracker.repository.UserRepository;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

@Service
public class ExpenseNotificationConsumer {

    private final ObjectMapper objectMapper;
    private final UserRepository userRepository;
    private final EmailService emailService;

    public ExpenseNotificationConsumer(ObjectMapper objectMapper,UserRepository userRepository,EmailService emailService) {
        this.objectMapper = objectMapper;
        this.userRepository = userRepository;
        this.emailService = emailService;
    }


    @KafkaListener(topics = "expense-events-json", groupId = "notification-group")
    public void consumeExpenseEvent(String message) throws Exception {

        ExpenseEvent event = objectMapper.readValue(message, ExpenseEvent.class);

        User user = userRepository.findById(event.getUserId())
                .orElseThrow(() ->
                        new RuntimeException("User not found: " + event.getUserId()));

        switch (event.getEventType()) {

            case "ExpenseCreatedEvent":
                emailService.sendExpenseCreatedNotification(user.getEmail(), event);
                break;

            case "ExpenseUpdatedEvent":
                emailService.sendExpenseUpdatedNotification(user.getEmail(), event);
                break;

            case "ExpenseDeletedEvent":
                emailService.sendExpenseDeletedNotification(user.getEmail(),event);
                break;

            default:
                System.out.println("Unknown event type: " + event.getEventType());
        }
    }
}
