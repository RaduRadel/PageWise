package com.pagewise.borrowing.messaging;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityEventPublisherTest {

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private AvailabilityEventPublisher publisher;

    @Test
    void publishBorrowedEvent_ShouldSendToCorrectExchangeAndRoutingKey() {
        publisher.publishBorrowedEvent("BOOK001", "USER001", "BR001");

        ArgumentCaptor<AvailabilityEvent> eventCaptor = ArgumentCaptor.forClass(AvailabilityEvent.class);
        verify(rabbitTemplate).convertAndSend(
                eq(QueueConfig.EXCHANGE_NAME),
                eq(QueueConfig.ROUTING_KEY),
                eventCaptor.capture()
        );

        AvailabilityEvent event = eventCaptor.getValue();
        assertEquals("BORROWED", event.getEventType());
        assertEquals("BOOK001", event.getBookId());
        assertEquals(-1, event.getQuantityDelta());
    }

    @Test
    void publishReturnedEvent_ShouldSendToCorrectExchangeAndRoutingKey() {
        publisher.publishReturnedEvent("BOOK002", "USER001", "BR002");

        ArgumentCaptor<AvailabilityEvent> eventCaptor = ArgumentCaptor.forClass(AvailabilityEvent.class);
        verify(rabbitTemplate).convertAndSend(
                eq(QueueConfig.EXCHANGE_NAME),
                eq(QueueConfig.ROUTING_KEY),
                eventCaptor.capture()
        );

        AvailabilityEvent event = eventCaptor.getValue();
        assertEquals("RETURNED", event.getEventType());
        assertEquals("BOOK002", event.getBookId());
        assertEquals(1, event.getQuantityDelta());
    }
}
