package com.pagewise.borrowing.service;

import com.pagewise.borrowing.client.CatalogServiceClient;
import com.pagewise.borrowing.client.UserServiceClient;
import com.pagewise.borrowing.dto.BookDTO;
import com.pagewise.borrowing.model.BorrowingRecord;
import com.pagewise.borrowing.repository.BorrowingRecordRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class BorrowingService {
    
    @Autowired
    private BorrowingRecordRepository borrowingRecordRepository;
    
    @Autowired
    private CatalogServiceClient catalogServiceClient;
    
    @Autowired
    private UserServiceClient userServiceClient;
    
    private static final int BORROWING_PERIOD_DAYS = 14;
    
    public List<BorrowingRecord> getAllBorrowingRecords() {
        return borrowingRecordRepository.findAll();
    }
    
    public BorrowingRecord getBorrowingRecordById(String id) {
        return borrowingRecordRepository.findById(id).orElse(null);
    }
    
    public BorrowingRecord borrowBook(String userId, String bookId) {
        if (!userServiceClient.validateUser(userId)) {
            throw new IllegalArgumentException("User not found or inactive");
        }
        
        BookDTO book = catalogServiceClient.getBook(bookId);
        if (book == null) {
            throw new IllegalArgumentException("Book not found");
        }
        if (!book.isAvailable() || book.getAvailableCopies() <= 0) {
            throw new IllegalArgumentException("Book is not available");
        }
        
        List<BorrowingRecord> existing = borrowingRecordRepository.findByUserId(userId);
        boolean alreadyBorrowed = existing.stream()
                .anyMatch(br -> br.getBookId().equals(bookId) && 
                              (br.getStatus() == BorrowingRecord.BorrowingStatus.BORROWED ||
                               br.getStatus() == BorrowingRecord.BorrowingStatus.OVERDUE));
        if (alreadyBorrowed) {
            throw new IllegalArgumentException("User already has this book borrowed");
        }
        
        LocalDate borrowDate = LocalDate.now();
        LocalDate dueDate = borrowDate.plusDays(BORROWING_PERIOD_DAYS);
        BorrowingRecord record = new BorrowingRecord(
            generateId(), userId, bookId, borrowDate, dueDate
        );
        
        BorrowingRecord saved = borrowingRecordRepository.save(record);
        
        catalogServiceClient.updateBookAvailability(bookId, book.getAvailableCopies() - 1);
        
        return saved;
    }
    
    public BorrowingRecord returnBook(String borrowingRecordId) {
        BorrowingRecord record = borrowingRecordRepository.findById(borrowingRecordId)
                .orElseThrow(() -> new IllegalArgumentException("Borrowing record not found"));
        
        if (record.getStatus() == BorrowingRecord.BorrowingStatus.RETURNED) {
            throw new IllegalArgumentException("Book already returned");
        }
        
        record.markAsReturned();
        BorrowingRecord saved = borrowingRecordRepository.save(record);
        
        BookDTO book = catalogServiceClient.getBook(record.getBookId());
        if (book != null) {
            catalogServiceClient.updateBookAvailability(
                record.getBookId(), 
                book.getAvailableCopies() + 1
            );
        }
        
        return saved;
    }
    
    public List<BorrowingRecord> getBorrowingRecordsByUser(String userId) {
        return borrowingRecordRepository.findByUserId(userId);
    }
    
    public List<BorrowingRecord> getBorrowingRecordsByBook(String bookId) {
        return borrowingRecordRepository.findByBookId(bookId);
    }
    
    public List<BorrowingRecord> getOverdueRecords() {
        LocalDate today = LocalDate.now();
        List<BorrowingRecord> overdue = borrowingRecordRepository
                .findByDueDateBeforeAndStatus(today, BorrowingRecord.BorrowingStatus.BORROWED);
        
        overdue.forEach(record -> {
            if (record.isOverdue()) {
                record.markAsOverdue();
                borrowingRecordRepository.save(record);
            }
        });
        
        return overdue;
    }
    
    public List<BorrowingRecord> getBorrowingRecordsByStatus(String status) {
        try {
            BorrowingRecord.BorrowingStatus borrowingStatus = 
                BorrowingRecord.BorrowingStatus.valueOf(status.toUpperCase());
            return borrowingRecordRepository.findByStatus(borrowingStatus);
        } catch (IllegalArgumentException e) {
            throw new IllegalArgumentException("Invalid status: " + status);
        }
    }
    
    private String generateId() {
        return "BR" + System.currentTimeMillis();
    }
}

