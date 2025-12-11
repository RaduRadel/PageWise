package com.pagewise.catalog.messaging;

import com.pagewise.catalog.service.CatalogService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

/**
 * Listener for book availability events from RabbitMQ.
 * Updates book availability in the catalog when events are received.
 */
@Component
public class AvailabilityEventListener {

    private static final Logger logger = LoggerFactory.getLogger(AvailabilityEventListener.class);

    @Autowired
    private CatalogService catalogService;

    @RabbitListener(queues = QueueConfig.AVAILABILITY_QUEUE)
    public void handleAvailabilityEvent(AvailabilityEvent event) {
        if (event == null) {
            logger.warn("Received null availability event");
            return;
        }

        try {
            logger.info("Processed availability event {} for book {} (delta {})",
                    event.getEventType(), event.getBookId(), event.getQuantityDelta());
            
            catalogService.applyAvailabilityDelta(event.getBookId(), event.getQuantityDelta());
            
        } catch (Exception e) {
            logger.error("Failed to process availability event {}: {}",
                    event.getEventId(), e.getMessage());
        }
    }
}
