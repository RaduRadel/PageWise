package com.pagewise.catalog.messaging;

import java.io.Serializable;
import java.time.Instant;

/**
 * Event received when book availability changes due to borrowing or returning.
 */
public class AvailabilityEvent implements Serializable {
    
    private String eventId;
    private String eventType;
    private String bookId;
    private String userId;
    private String borrowingRecordId;
    private int quantityDelta;
    private Instant occurredAt;
    
    public AvailabilityEvent() {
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
}
