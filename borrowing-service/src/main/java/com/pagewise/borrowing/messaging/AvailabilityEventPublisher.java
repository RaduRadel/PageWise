package com.pagewise.borrowing.messaging;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Publisher for book availability events.
 * Sends events to RabbitMQ when books are borrowed or returned.
 */
@Component
public class AvailabilityEventPublisher {

    private static final Logger logger = LoggerFactory.getLogger(AvailabilityEventPublisher.class);

    @Autowired
    private RabbitTemplate rabbitTemplate;

    public void publishBorrowedEvent(String bookId, String userId, String borrowingRecordId) {
        AvailabilityEvent event = AvailabilityEvent.borrowed(bookId, userId, borrowingRecordId);
        publish(event);
    }

    public void publishReturnedEvent(String bookId, String userId, String borrowingRecordId) {
        AvailabilityEvent event = AvailabilityEvent.returned(bookId, userId, borrowingRecordId);
        publish(event);
    }

    private void publish(AvailabilityEvent event) {
        try {
            rabbitTemplate.convertAndSend(
                QueueConfig.EXCHANGE_NAME,
                QueueConfig.ROUTING_KEY,
                event
            );
            logger.info("Published availability event {} for book {} (delta {})",
                    event.getEventType(), event.getBookId(), event.getQuantityDelta());
        } catch (Exception e) {
            logger.error("Failed to publish availability event for book {}: {}",
                    event.getBookId(), e.getMessage());
        }
    }
}
