package com.pagewise.catalog.service;

import com.pagewise.catalog.model.Book;
import com.pagewise.catalog.repository.BookRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CatalogServiceTest {

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private CatalogService catalogService;

    private Book testBook;

    @BeforeEach
    void setUp() {
        testBook = new Book("BOOK001", "Test Book", "Test Author",
                "Fiction", "123-456", LocalDate.now(), 5);
    }

    @Test
    void getAllBooks_ShouldReturnAllBooks() {
        List<Book> books = Arrays.asList(testBook, new Book());
        when(bookRepository.findAll()).thenReturn(books);

        List<Book> result = catalogService.getAllBooks();

        assertEquals(2, result.size());
        verify(bookRepository).findAll();
    }

    @Test
    void getBookById_WhenBookExists_ShouldReturnBook() {
        when(bookRepository.findById("BOOK001")).thenReturn(Optional.of(testBook));

        Book result = catalogService.getBookById("BOOK001");

        assertNotNull(result);
        assertEquals("Test Book", result.getTitle());
    }

    @Test
    void getBookById_WhenBookNotExists_ShouldReturnNull() {
        when(bookRepository.findById("INVALID")).thenReturn(Optional.empty());

        Book result = catalogService.getBookById("INVALID");

        assertNull(result);
    }

    @Test
    void createBook_ShouldSaveAndReturnBook() {
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        Book result = catalogService.createBook(testBook);

        assertNotNull(result);
        assertEquals("BOOK001", result.getId());
        verify(bookRepository).save(testBook);
    }

    @Test
    void updateBook_WhenBookExists_ShouldUpdateAndReturn() {
        when(bookRepository.existsById("BOOK001")).thenReturn(true);
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        Book result = catalogService.updateBook(testBook);

        assertNotNull(result);
        verify(bookRepository).save(testBook);
    }

    @Test
    void updateBook_WhenBookNotExists_ShouldReturnNull() {
        when(bookRepository.existsById("BOOK001")).thenReturn(false);

        Book result = catalogService.updateBook(testBook);

        assertNull(result);
        verify(bookRepository, never()).save(any());
    }

    @Test
    void deleteBook_ShouldCallRepositoryDelete() {
        doNothing().when(bookRepository).deleteById("BOOK001");

        catalogService.deleteBook("BOOK001");

        verify(bookRepository).deleteById("BOOK001");
    }

    @Test
    void applyAvailabilityDelta_WhenBorrowing_ShouldDecrementCopies() {
        when(bookRepository.findById("BOOK001")).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        catalogService.applyAvailabilityDelta("BOOK001", -1);

        assertEquals(4, testBook.getAvailableCopies());
        verify(bookRepository).save(testBook);
    }

    @Test
    void applyAvailabilityDelta_WhenReturning_ShouldIncrementCopies() {
        testBook.setAvailableCopies(4);
        when(bookRepository.findById("BOOK001")).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        catalogService.applyAvailabilityDelta("BOOK001", 1);

        assertEquals(5, testBook.getAvailableCopies());
        verify(bookRepository).save(testBook);
    }

    @Test
    void applyAvailabilityDelta_ShouldNotGoBelowZero() {
        testBook.setAvailableCopies(0);
        when(bookRepository.findById("BOOK001")).thenReturn(Optional.of(testBook));
        when(bookRepository.save(any(Book.class))).thenReturn(testBook);

        catalogService.applyAvailabilityDelta("BOOK001", -1);

        assertEquals(0, testBook.getAvailableCopies());
    }
}
