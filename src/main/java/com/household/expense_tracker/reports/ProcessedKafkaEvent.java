package com.household.expense_tracker.reports;

import jakarta.persistence.*;

import java.util.UUID;

@Entity
@Table(name="processed_kafka_events")
public class ProcessedKafkaEvent {


        @Id
        @GeneratedValue(strategy = GenerationType.IDENTITY)
        private Long id;

        @Column(name = "event_id", nullable = false, unique = true)
        private UUID eventId;

        public ProcessedKafkaEvent() {
        }

        public ProcessedKafkaEvent(UUID eventId) {
            this.eventId = eventId;
        }

        public Long getId() {
            return id;
        }

        public UUID getEventId() {
            return eventId;
        }
}
