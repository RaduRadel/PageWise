package com.pagewise.user.config;

import com.pagewise.user.model.User;
import com.pagewise.user.repository.UserRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Loads sample user data on application startup for demonstration purposes.
 */
@Configuration
public class DataLoader {

    private static final Logger logger = LoggerFactory.getLogger(DataLoader.class);

    @Bean
    CommandLineRunner initDatabase(UserRepository repository) {
        return args -> {
            if (repository.count() == 0) {
                logger.info("Loading sample user data...");
                
                repository.save(new User("USER001", "Alice Johnson", "alice@example.com",
                        User.UserType.READER));
                
                repository.save(new User("USER002", "Bob Smith", "bob@example.com",
                        User.UserType.READER));
                
                repository.save(new User("USER003", "Carol Williams", "carol@example.com",
                        User.UserType.LIBRARIAN));
                
                logger.info("Sample user data loaded: {} users", repository.count());
            }
        };
    }
}
