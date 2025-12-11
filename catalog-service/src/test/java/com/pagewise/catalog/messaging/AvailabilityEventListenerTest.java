package com.pagewise.catalog.messaging;

import com.pagewise.catalog.service.CatalogService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;

import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AvailabilityEventListenerTest {

    @Mock
    private CatalogService catalogService;

    @InjectMocks
    private AvailabilityEventListener listener;

    @Test
    void handleAvailabilityEvent_WhenBorrowEvent_ShouldCallApplyDelta() {
        AvailabilityEvent event = new AvailabilityEvent();
        event.setEventId("EVT001");
        event.setEventType("BORROWED");
        event.setBookId("BOOK001");
        event.setQuantityDelta(-1);
        event.setOccurredAt(Instant.now());

        listener.handleAvailabilityEvent(event);

        verify(catalogService).applyAvailabilityDelta("BOOK001", -1);
    }

    @Test
    void handleAvailabilityEvent_WhenReturnEvent_ShouldCallApplyDelta() {
        AvailabilityEvent event = new AvailabilityEvent();
        event.setEventId("EVT002");
        event.setEventType("RETURNED");
        event.setBookId("BOOK001");
        event.setQuantityDelta(1);
        event.setOccurredAt(Instant.now());

        listener.handleAvailabilityEvent(event);

        verify(catalogService).applyAvailabilityDelta("BOOK001", 1);
    }

    @Test
    void handleAvailabilityEvent_WhenNullEvent_ShouldNotThrow() {
        listener.handleAvailabilityEvent(null);

        verifyNoInteractions(catalogService);
    }

    @Test
    void handleAvailabilityEvent_WhenServiceThrows_ShouldNotPropagate() {
        AvailabilityEvent event = new AvailabilityEvent();
        event.setEventId("EVT003");
        event.setEventType("BORROWED");
        event.setBookId("BOOK001");
        event.setQuantityDelta(-1);
        
        doThrow(new RuntimeException("Book not found"))
                .when(catalogService).applyAvailabilityDelta(anyString(), anyInt());

        // Should not throw
        listener.handleAvailabilityEvent(event);
    }
}
