package com.household.expense_tracker.repository;

import com.household.expense_tracker.entity.OutboxEvent;
import com.household.expense_tracker.entity.OutboxStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface OutboxEventRepository extends JpaRepository<OutboxEvent, Long> {

    List<OutboxEvent> findByStatusOrderByCreatedAtAsc(OutboxStatus status);
}

