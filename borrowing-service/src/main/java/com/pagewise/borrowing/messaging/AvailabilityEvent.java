package com.pagewise.borrowing.messaging;

import java.io.Serializable;
import java.time.Instant;
import java.util.UUID;

/**
 * Event published when book availability changes due to borrowing or returning.
 * This event is consumed by the Catalog Service to update book availability.
 */
public class AvailabilityEvent implements Serializable {
    
    private String eventId;
    private String eventType;  // BORROWED or RETURNED
    private String bookId;
    private String userId;
    private String borrowingRecordId;
    private int quantityDelta;  // -1 for borrow, +1 for return
    private Instant occurredAt;
    
    public AvailabilityEvent() {
    }
    
    public AvailabilityEvent(String eventId, String eventType, String bookId, 
                             String userId, String borrowingRecordId, 
                             int quantityDelta, Instant occurredAt) {
        this.eventId = eventId;
        this.eventType = eventType;
        this.bookId = bookId;
        this.userId = userId;
        this.borrowingRecordId = borrowingRecordId;
        this.quantityDelta = quantityDelta;
        this.occurredAt = occurredAt;
    }
    
    public static AvailabilityEvent borrowed(String bookId, String userId, String borrowingRecordId) {
        return new AvailabilityEvent(
            UUID.randomUUID().toString(),
            "BORROWED",
            bookId,
            userId,
            borrowingRecordId,
            -1,
            Instant.now()
        );
    }
    
    public static AvailabilityEvent returned(String bookId, String userId, String borrowingRecordId) {
        return new AvailabilityEvent(
            UUID.randomUUID().toString(),
            "RETURNED",
            bookId,
            userId,
            borrowingRecordId,
            1,
            Instant.now()
        );
    }
    
    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    
    public String getEventType() { return eventType; }
    public void setEventType(String eventType) { this.eventType = eventType; }
    
    public String getBookId() { return bookId; }
    public void setBookId(String bookId) { this.bookId = bookId; }
    
    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }
    
    public String getBorrowingRecordId() { return borrowingRecordId; }
    public void setBorrowingRecordId(String borrowingRecordId) { this.borrowingRecordId = borrowingRecordId; }
    
    public int getQuantityDelta() { return quantityDelta; }
    public void setQuantityDelta(int quantityDelta) { this.quantityDelta = quantityDelta; }
    
    public Instant getOccurredAt() { return occurredAt; }
    public void setOccurredAt(Instant occurredAt) { this.occurredAt = occurredAt; }
    
    @Override
    public String toString() {
        return "AvailabilityEvent{" +
                "eventId='" + eventId + '\'' +
                ", eventType='" + eventType + '\'' +
                ", bookId='" + bookId + '\'' +
                ", quantityDelta=" + quantityDelta +
                '}';
    }
}
