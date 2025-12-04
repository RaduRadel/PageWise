package com.pagewise.borrowing.controller;

import com.pagewise.borrowing.model.BorrowingRecord;
import com.pagewise.borrowing.service.BorrowingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/borrowing")
@CrossOrigin(origins = "*")
public class BorrowingController {
    
    @Autowired
    private BorrowingService borrowingService;
    
    @GetMapping("/records")
    public ResponseEntity<List<BorrowingRecord>> getAllBorrowingRecords() {
        List<BorrowingRecord> records = borrowingService.getAllBorrowingRecords();
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/records/{id}")
    public ResponseEntity<BorrowingRecord> getBorrowingRecordById(@PathVariable String id) {
        BorrowingRecord record = borrowingService.getBorrowingRecordById(id);
        if (record != null) {
            return ResponseEntity.ok(record);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/borrow")
    public ResponseEntity<?> borrowBook(@RequestBody Map<String, String> request) {
        try {
            String userId = request.get("userId");
            String bookId = request.get("bookId");
            
            if (userId == null || bookId == null) {
                return ResponseEntity.badRequest().body("userId and bookId are required");
            }
            
            BorrowingRecord record = borrowingService.borrowBook(userId, bookId);
            return ResponseEntity.status(HttpStatus.CREATED).body(record);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @PostMapping("/return/{id}")
    public ResponseEntity<?> returnBook(@PathVariable String id) {
        try {
            BorrowingRecord record = borrowingService.returnBook(id);
            return ResponseEntity.ok(record);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
    
    @GetMapping("/records/user/{userId}")
    public ResponseEntity<List<BorrowingRecord>> getBorrowingRecordsByUser(@PathVariable String userId) {
        List<BorrowingRecord> records = borrowingService.getBorrowingRecordsByUser(userId);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/records/book/{bookId}")
    public ResponseEntity<List<BorrowingRecord>> getBorrowingRecordsByBook(@PathVariable String bookId) {
        List<BorrowingRecord> records = borrowingService.getBorrowingRecordsByBook(bookId);
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/records/overdue")
    public ResponseEntity<List<BorrowingRecord>> getOverdueRecords() {
        List<BorrowingRecord> records = borrowingService.getOverdueRecords();
        return ResponseEntity.ok(records);
    }
    
    @GetMapping("/records/status/{status}")
    public ResponseEntity<?> getBorrowingRecordsByStatus(@PathVariable String status) {
        try {
            List<BorrowingRecord> records = borrowingService.getBorrowingRecordsByStatus(status);
            return ResponseEntity.ok(records);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }
}

