package com.pagewise.catalog.service;

import com.pagewise.catalog.model.Book;
import com.pagewise.catalog.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class CatalogService {
    
    private static final Logger logger = LoggerFactory.getLogger(CatalogService.class);
    
    @Autowired
    private BookRepository bookRepository;
    
    public List<Book> getAllBooks() {
        return bookRepository.findAll();
    }
    
    public Book getBookById(String id) {
        return bookRepository.findById(id).orElse(null);
    }
    
    public Book createBook(Book book) {
        return bookRepository.save(book);
    }
    
    public Book updateBook(Book book) {
        if (bookRepository.existsById(book.getId())) {
            return bookRepository.save(book);
        }
        return null;
    }
    
    public void deleteBook(String id) {
        bookRepository.deleteById(id);
    }
    
    public List<Book> searchBooks(String query) {
        if (query == null || query.trim().isEmpty()) {
            return getAllBooks();
        }
        return bookRepository.searchBooks(query);
    }
    
    public List<Book> getAvailableBooks() {
        return bookRepository.findByIsAvailableTrue();
    }
    
    public List<Book> getBooksByGenre(String genre) {
        return bookRepository.findByGenreIgnoreCase(genre);
    }
    
    public List<Book> getBooksByAuthor(String author) {
        return bookRepository.findByAuthorContainingIgnoreCase(author);
    }
    
    public List<Book> sortByTitle(List<Book> books) {
        return books.stream()
                .sorted(Comparator.comparing(Book::getTitle))
                .collect(Collectors.toList());
    }
    
    public List<Book> sortByAuthor(List<Book> books) {
        return books.stream()
                .sorted(Comparator.comparing(Book::getAuthor))
                .collect(Collectors.toList());
    }
    
    public List<Book> sortByGenre(List<Book> books) {
        return books.stream()
                .sorted(Comparator.comparing(Book::getGenre))
                .collect(Collectors.toList());
    }
    
    public List<Book> sortByPublicationDate(List<Book> books) {
        return books.stream()
                .sorted(Comparator.comparing(Book::getPublicationDate).reversed())
                .collect(Collectors.toList());
    }
    
    public void updateBookAvailability(String bookId, int availableCopies) {
        Book book = getBookById(bookId);
        if (book != null) {
            book.setAvailableCopies(availableCopies);
            bookRepository.save(book);
        }
    }
    
    /**
     * Apply a delta to the book's available copies (used by message queue consumer).
     * @param bookId The book ID
     * @param delta The change in copies (-1 for borrow, +1 for return)
     */
    public void applyAvailabilityDelta(String bookId, int delta) {
        Book book = getBookById(bookId);
        if (book != null) {
            int newAvailable = book.getAvailableCopies() + delta;
            newAvailable = Math.max(0, Math.min(newAvailable, book.getTotalCopies()));
            book.setAvailableCopies(newAvailable);
            bookRepository.save(book);
            logger.info("Adjusted availability for book {} by {}. New availableCopies={}",
                    bookId, delta, newAvailable);
        } else {
            logger.warn("Book not found for availability update: {}", bookId);
        }
    }
}

