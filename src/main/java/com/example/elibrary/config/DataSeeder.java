package com.example.elibrary.config;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.ItemType;
import com.example.elibrary.repository.BookRepository;
import org.springframework.boot.CommandLineRunner;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration
public class DataSeeder {

    @Bean
    CommandLineRunner seedBooks(BookRepository bookRepository) {
        return args -> {
            List<Book> defaults = List.of(
                    new Book("Designing Data-Intensive Applications", "Martin Kleppmann", ItemType.BOOK, "978-1449373320", 3),
                    new Book("Effective Java", "Joshua Bloch", ItemType.BOOK, "978-0134685991", 2),
                    new Book("ACM Queue - Distributed Systems Issue", "ACM", ItemType.JOURNAL, "ISSN-1542-7730", 4)
            );
            for (Book item : defaults) {
                if (bookRepository.findByIdentifier(item.getIdentifier()).isEmpty()) {
                    bookRepository.save(item);
                }
            }
        };
    }
}