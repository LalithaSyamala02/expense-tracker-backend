package com.household.expense_tracker.service.impl;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.json.JsonMapper;
import com.household.expense_tracker.entity.OutboxEvent;
import com.household.expense_tracker.entity.OutboxStatus;
import com.household.expense_tracker.event.ExpenseEvent;
import com.household.expense_tracker.repository.OutboxEventRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class OutboxService {

    private final OutboxEventRepository outboxEventRepository;
    private final JsonMapper jsonMapper;

    public OutboxService(
            OutboxEventRepository outboxEventRepository,
            JsonMapper jsonMapper) {
        this.outboxEventRepository = outboxEventRepository;
        this.jsonMapper = jsonMapper;
    }

    public void saveEvent(ExpenseEvent event) {
        try {
            String payload = jsonMapper.writeValueAsString(event);

            OutboxEvent outboxEvent = new OutboxEvent();
            outboxEvent.setEventId(event.getEventId());
            outboxEvent.setEventType(event.getEventType());
            outboxEvent.setPayload(payload);
            outboxEvent.setStatus(OutboxStatus.PENDING);
            outboxEvent.setCreatedAt(LocalDateTime.now());

            outboxEventRepository.save(outboxEvent);

        } catch (JacksonException e) {
            throw new IllegalStateException(
                    "Failed to serialize expense event", e);
        }
    }
}

