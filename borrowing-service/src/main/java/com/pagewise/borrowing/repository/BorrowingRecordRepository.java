package com.pagewise.borrowing.repository;

import com.pagewise.borrowing.model.BorrowingRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface BorrowingRecordRepository extends JpaRepository<BorrowingRecord, String> {
    List<BorrowingRecord> findByUserId(String userId);
    List<BorrowingRecord> findByBookId(String bookId);
    List<BorrowingRecord> findByStatus(BorrowingRecord.BorrowingStatus status);
    List<BorrowingRecord> findByDueDateBeforeAndStatus(LocalDate date, BorrowingRecord.BorrowingStatus status);
}

