package com.example.elibrary.dto;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.ItemType;

public record BookResponse(
        Long id,
        String title,
        String author,
        ItemType type,
        String identifier,
        int totalCopies,
        int availableCopies,
        boolean available
) {
    public static BookResponse from(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getType(),
                book.getIdentifier(),
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getAvailableCopies() > 0
        );
    }
}