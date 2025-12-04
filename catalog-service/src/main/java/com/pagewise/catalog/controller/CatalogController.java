package com.pagewise.catalog.controller;

import com.pagewise.catalog.model.Book;
import com.pagewise.catalog.service.CatalogService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/catalog")
@CrossOrigin(origins = "*")
public class CatalogController {
    
    @Autowired
    private CatalogService catalogService;
    
    @GetMapping("/books")
    public ResponseEntity<List<Book>> getAllBooks(
            @RequestParam(required = false) String sortBy) {
        List<Book> books = catalogService.getAllBooks();
        
        if (sortBy != null) {
            switch (sortBy.toLowerCase()) {
                case "title":
                    books = catalogService.sortByTitle(books);
                    break;
                case "author":
                    books = catalogService.sortByAuthor(books);
                    break;
                case "genre":
                    books = catalogService.sortByGenre(books);
                    break;
                case "date":
                    books = catalogService.sortByPublicationDate(books);
                    break;
            }
        }
        
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/books/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable String id) {
        Book book = catalogService.getBookById(id);
        if (book != null) {
            return ResponseEntity.ok(book);
        }
        return ResponseEntity.notFound().build();
    }
    
    @PostMapping("/books")
    public ResponseEntity<Book> createBook(@RequestBody Book book) {
        Book created = catalogService.createBook(book);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }
    
    @PutMapping("/books/{id}")
    public ResponseEntity<Book> updateBook(@PathVariable String id, @RequestBody Book book) {
        book.setId(id);
        Book updated = catalogService.updateBook(book);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }
    
    @DeleteMapping("/books/{id}")
    public ResponseEntity<Void> deleteBook(@PathVariable String id) {
        catalogService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
    
    @GetMapping("/books/search")
    public ResponseEntity<List<Book>> searchBooks(@RequestParam String query) {
        List<Book> books = catalogService.searchBooks(query);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/books/available")
    public ResponseEntity<List<Book>> getAvailableBooks() {
        List<Book> books = catalogService.getAvailableBooks();
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/books/genre/{genre}")
    public ResponseEntity<List<Book>> getBooksByGenre(@PathVariable String genre) {
        List<Book> books = catalogService.getBooksByGenre(genre);
        return ResponseEntity.ok(books);
    }
    
    @GetMapping("/books/author/{author}")
    public ResponseEntity<List<Book>> getBooksByAuthor(@PathVariable String author) {
        List<Book> books = catalogService.getBooksByAuthor(author);
        return ResponseEntity.ok(books);
    }
    
    @PutMapping("/books/{id}/availability")
    public ResponseEntity<Void> updateAvailability(
            @PathVariable String id,
            @RequestParam int availableCopies) {
        catalogService.updateBookAvailability(id, availableCopies);
        return ResponseEntity.ok().build();
    }
}

