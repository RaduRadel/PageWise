package com.pagewise.borrowing.client;

import com.pagewise.borrowing.dto.BookDTO;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;

@Component
public class CatalogServiceClient {
    
    private final WebClient webClient;
    
    public CatalogServiceClient(WebClient.Builder webClientBuilder,
                               @Value("${services.catalog.url:http://catalog-service:8081}") String catalogServiceUrl) {
        this.webClient = webClientBuilder.baseUrl(catalogServiceUrl).build();
    }
    
    public BookDTO getBook(String bookId) {
        try {
            return webClient.get()
                    .uri("/api/catalog/books/{id}", bookId)
                    .retrieve()
                    .bodyToMono(BookDTO.class)
                    .block();
        } catch (Exception e) {
            return null;
        }
    }
    
    public void updateBookAvailability(String bookId, int availableCopies) {
        try {
            webClient.put()
                    .uri(uriBuilder -> uriBuilder
                            .path("/api/catalog/books/{id}/availability")
                            .queryParam("availableCopies", availableCopies)
                            .build(bookId))
                    .retrieve()
                    .bodyToMono(Void.class)
                    .block();
        } catch (Exception e) {
            System.err.println("Failed to update book availability: " + e.getMessage());
        }
    }
}

