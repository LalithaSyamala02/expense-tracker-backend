package com.household.expense_tracker.service.impl;

import com.household.expense_tracker.entity.OutboxEvent;
import com.household.expense_tracker.entity.OutboxStatus;
import com.household.expense_tracker.repository.OutboxEventRepository;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.concurrent.TimeUnit;

@Service
public class OutboxEventPublisher {
    private final OutboxEventRepository outboxEventRepository;
    private final KafkaTemplate<String, String> kafkaTemplate;

    public OutboxEventPublisher(
            OutboxEventRepository outboxEventRepository,
            KafkaTemplate<String, String> kafkaTemplate) {

        this.outboxEventRepository = outboxEventRepository;
        this.kafkaTemplate = kafkaTemplate;
    }

    @Scheduled(fixedDelay = 15000)
    public void publishPendingEvents() {

        List<OutboxEvent> pendingEvents = outboxEventRepository.findByStatusOrderByCreatedAtAsc(OutboxStatus.PENDING);

        for (OutboxEvent event : pendingEvents) {

            try {
                System.out.println("Attempting to publish event: " + event.getEventId());
                kafkaTemplate.send("expense-events-json",event.getEventId().toString(),event.getPayload())
                        .get(10, TimeUnit.SECONDS);

                event.setStatus(OutboxStatus.PUBLISHED);
                outboxEventRepository.save(event);

                System.out.println("Outbox event published successfully: "+ event.getEventId());

            } catch (Exception e) {

                System.err.println("Failed to publish outbox event: " + event.getEventId());
                e.printStackTrace();
            }
        }
    }
}
