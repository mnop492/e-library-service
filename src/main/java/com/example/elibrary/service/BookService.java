package com.example.elibrary.service;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.ItemType;
import com.example.elibrary.dto.BookResponse;
import com.example.elibrary.exception.ResourceNotFoundException;
import com.example.elibrary.repository.BookRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@Transactional(readOnly = true)
public class BookService {

    private final BookRepository bookRepository;

    public BookService(BookRepository bookRepository) {
        this.bookRepository = bookRepository;
    }

    public Page<BookResponse> browseBooks(ItemType type, String keyword, Pageable pageable) {
        return bookRepository.searchBooks(type, keyword, pageable)
                .map(BookResponse::from);
    }

    public BookResponse getBookDetails(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));
        return BookResponse.from(book);
    }
}