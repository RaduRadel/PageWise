package com.pagewise.borrowing.service;

import com.pagewise.borrowing.client.CatalogServiceClient;
import com.pagewise.borrowing.client.UserServiceClient;
import com.pagewise.borrowing.dto.BookDTO;
import com.pagewise.borrowing.messaging.AvailabilityEventPublisher;
import com.pagewise.borrowing.model.BorrowingRecord;
import com.pagewise.borrowing.repository.BorrowingRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Collections;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BorrowingRecordRepository borrowingRecordRepository;

    @Mock
    private CatalogServiceClient catalogServiceClient;

    @Mock
    private UserServiceClient userServiceClient;

    @Mock
    private AvailabilityEventPublisher availabilityEventPublisher;

    @InjectMocks
    private BorrowingService borrowingService;

    private BookDTO testBook;
    private BorrowingRecord testRecord;

    @BeforeEach
    void setUp() {
        testBook = new BookDTO();
        testBook.setId("BOOK001");
        testBook.setTitle("Test Book");
        testBook.setAvailable(true);
        testBook.setAvailableCopies(5);

        testRecord = new BorrowingRecord("BR001", "USER001", "BOOK001",
                LocalDate.now(), LocalDate.now().plusDays(14));
    }

    @Test
    void borrowBook_WhenValid_ShouldCreateRecordAndPublishEvent() {
        when(userServiceClient.validateUser("USER001")).thenReturn(true);
        when(catalogServiceClient.getBook("BOOK001")).thenReturn(testBook);
        when(borrowingRecordRepository.findByUserId("USER001")).thenReturn(Collections.emptyList());
        when(borrowingRecordRepository.save(any(BorrowingRecord.class))).thenReturn(testRecord);

        BorrowingRecord result = borrowingService.borrowBook("USER001", "BOOK001");

        assertNotNull(result);
        verify(availabilityEventPublisher).publishBorrowedEvent(eq("BOOK001"), eq("USER001"), any());
    }

    @Test
    void borrowBook_WhenUserInvalid_ShouldThrowException() {
        when(userServiceClient.validateUser("USER001")).thenReturn(false);

        assertThrows(IllegalArgumentException.class,
                () -> borrowingService.borrowBook("USER001", "BOOK001"));

        verifyNoInteractions(availabilityEventPublisher);
    }

    @Test
    void borrowBook_WhenBookNotFound_ShouldThrowException() {
        when(userServiceClient.validateUser("USER001")).thenReturn(true);
        when(catalogServiceClient.getBook("BOOK001")).thenReturn(null);

        assertThrows(IllegalArgumentException.class,
                () -> borrowingService.borrowBook("USER001", "BOOK001"));

        verifyNoInteractions(availabilityEventPublisher);
    }

    @Test
    void borrowBook_WhenBookNotAvailable_ShouldThrowException() {
        testBook.setAvailable(false);
        testBook.setAvailableCopies(0);
        when(userServiceClient.validateUser("USER001")).thenReturn(true);
        when(catalogServiceClient.getBook("BOOK001")).thenReturn(testBook);

        assertThrows(IllegalArgumentException.class,
                () -> borrowingService.borrowBook("USER001", "BOOK001"));

        verifyNoInteractions(availabilityEventPublisher);
    }

    @Test
    void returnBook_WhenValid_ShouldMarkReturnedAndPublishEvent() {
        when(borrowingRecordRepository.findById("BR001")).thenReturn(Optional.of(testRecord));
        when(borrowingRecordRepository.save(any(BorrowingRecord.class))).thenReturn(testRecord);

        BorrowingRecord result = borrowingService.returnBook("BR001");

        assertNotNull(result);
        assertEquals(BorrowingRecord.BorrowingStatus.RETURNED, result.getStatus());
        verify(availabilityEventPublisher).publishReturnedEvent(eq("BOOK001"), eq("USER001"), any());
    }

    @Test
    void returnBook_WhenRecordNotFound_ShouldThrowException() {
        when(borrowingRecordRepository.findById("INVALID")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class,
                () -> borrowingService.returnBook("INVALID"));

        verifyNoInteractions(availabilityEventPublisher);
    }

    @Test
    void returnBook_WhenAlreadyReturned_ShouldThrowException() {
        testRecord.markAsReturned();
        when(borrowingRecordRepository.findById("BR001")).thenReturn(Optional.of(testRecord));

        assertThrows(IllegalArgumentException.class,
                () -> borrowingService.returnBook("BR001"));

        verifyNoInteractions(availabilityEventPublisher);
    }

    @Test
    void getBorrowingRecordsByUser_ShouldReturnUserRecords() {
        when(borrowingRecordRepository.findByUserId("USER001"))
                .thenReturn(Collections.singletonList(testRecord));

        var result = borrowingService.getBorrowingRecordsByUser("USER001");

        assertEquals(1, result.size());
        assertEquals("USER001", result.get(0).getUserId());
    }
}
