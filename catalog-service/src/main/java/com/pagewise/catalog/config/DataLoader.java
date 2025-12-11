package com.pagewise.catalog.config;

import com.pagewise.catalog.model.Book;
import com.pagewise.catalog.repository.BookRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.LocalDate;

/**
 * Loads sample book data on application startup for demonstration purposes.
 */
@Configuration
public class DataLoader {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    CommandLineRunner initDatabase(BookRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                logger.info("Loading sample book data...");
                
                repository.save(new Book("BOOK001", "The Great Gatsby", "F. Scott Fitzgerald",
                        "Fiction", "978-0743273565", LocalDate.of(1925, 4, 10), 5));
                
                repository.save(new Book("BOOK002", "1984", "George Orwell",
                        "Dystopian", "978-0451524935", LocalDate.of(1949, 6, 8), 3));
                
                repository.save(new Book("BOOK003", "To Kill a Mockingbird", "Harper Lee",
                        "Fiction", "978-0061120084", LocalDate.of(1960, 7, 11), 4));
                
                repository.save(new Book("BOOK004", "Clean Code", "Robert C. Martin",
                        "Technology", "978-0132350884", LocalDate.of(2008, 8, 1), 2));
                
                repository.save(new Book("BOOK005", "Design Patterns", "Gang of Four",
                        "Technology", "978-0201633610", LocalDate.of(1994, 10, 31), 3));
                
                logger.info("Sample book data loaded: {} books", repository.count());
            }
        };
    }
}
