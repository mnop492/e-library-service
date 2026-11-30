package com.example.elibrary.controller;

import com.example.elibrary.domain.ItemType;
import com.example.elibrary.dto.BookResponse;
import com.example.elibrary.dto.BorrowRecordResponse;
import com.example.elibrary.dto.BorrowRequest;
import com.example.elibrary.service.BookService;
import com.example.elibrary.service.BorrowingService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1")
public class BookBorrowingController {

    private final BookService bookService;
    private final BorrowingService borrowingService;

    public BookBorrowingController(BookService bookService, BorrowingService borrowingService) {
        this.bookService = bookService;
        this.borrowingService = borrowingService;
    }

    @GetMapping("/books")
    public Page<BookResponse> browseBooks(
            @RequestParam(required = false) ItemType type,
            @RequestParam(required = false) String keyword,
            @PageableDefault(size = 10, sort = "id") Pageable pageable
    ) {
        return bookService.browseBooks(type, keyword, pageable);
    }

    @GetMapping("/books/{id}")
    public BookResponse getBookDetails(@PathVariable Long id) {
        return bookService.getBookDetails(id);
    }

    @PostMapping("/borrowings")
    @ResponseStatus(HttpStatus.CREATED)
    public BorrowRecordResponse borrowBook(@Valid @RequestBody BorrowRequest request) {
        return borrowingService.borrowBook(request);
    }

    @PostMapping("/borrowings/{borrowingId}/return")
    public BorrowRecordResponse returnBook(@PathVariable Long borrowingId) {
        return borrowingService.returnBook(borrowingId);
    }

    @GetMapping("/borrowings/active")
    public List<BorrowRecordResponse> getCurrentlyBorrowedBooks(@RequestParam String userId) {
        return borrowingService.getCurrentlyBorrowedBooks(userId);
    }
}