package com.pagewise.borrowing.messaging;

import org.junit.jupiter.api.Test;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class AvailabilityEventTest {

    @Test
    void borrowed_ShouldCreateEventWithNegativeDelta() {
        AvailabilityEvent event = AvailabilityEvent.borrowed("BOOK001", "USER001", "BR001");

        assertNotNull(event.getEventId());
        assertEquals("BORROWED", event.getEventType());
        assertEquals("BOOK001", event.getBookId());
        assertEquals("USER001", event.getUserId());
        assertEquals("BR001", event.getBorrowingRecordId());
        assertEquals(-1, event.getQuantityDelta());
        assertNotNull(event.getOccurredAt());
    }

    @Test
    void returned_ShouldCreateEventWithPositiveDelta() {
        AvailabilityEvent event = AvailabilityEvent.returned("BOOK001", "USER001", "BR001");

        assertNotNull(event.getEventId());
        assertEquals("RETURNED", event.getEventType());
        assertEquals("BOOK001", event.getBookId());
        assertEquals("USER001", event.getUserId());
        assertEquals("BR001", event.getBorrowingRecordId());
        assertEquals(1, event.getQuantityDelta());
        assertNotNull(event.getOccurredAt());
    }

    @Test
    void constructor_ShouldSetAllFields() {
        Instant now = Instant.now();
        AvailabilityEvent event = new AvailabilityEvent(
                "EVT001", "BORROWED", "BOOK001", "USER001", "BR001", -1, now);

        assertEquals("EVT001", event.getEventId());
        assertEquals("BORROWED", event.getEventType());
        assertEquals("BOOK001", event.getBookId());
        assertEquals("USER001", event.getUserId());
        assertEquals("BR001", event.getBorrowingRecordId());
        assertEquals(-1, event.getQuantityDelta());
        assertEquals(now, event.getOccurredAt());
    }

    @Test
    void defaultConstructor_ShouldCreateEmptyEvent() {
        AvailabilityEvent event = new AvailabilityEvent();

        assertNull(event.getEventId());
        assertNull(event.getEventType());
        assertNull(event.getBookId());
    }

    @Test
    void toString_ShouldContainRelevantInfo() {
        AvailabilityEvent event = AvailabilityEvent.borrowed("BOOK001", "USER001", "BR001");

        String str = event.toString();

        assertTrue(str.contains("BORROWED"));
        assertTrue(str.contains("BOOK001"));
        assertTrue(str.contains("-1"));
    }
}
