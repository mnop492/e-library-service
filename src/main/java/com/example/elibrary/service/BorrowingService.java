package com.example.elibrary.service;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.domain.BorrowStatus;
import com.example.elibrary.dto.BorrowRecordResponse;
import com.example.elibrary.dto.BorrowRequest;
import com.example.elibrary.exception.BusinessRuleException;
import com.example.elibrary.exception.ResourceNotFoundException;
import com.example.elibrary.repository.BookRepository;
import com.example.elibrary.repository.BorrowRecordRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class BorrowingService {

    private static final int MAX_ACTIVE_BORROWS_PER_USER = 5;
    private static final int DEFAULT_LOAN_DAYS = 14;

    private final BookRepository bookRepository;
    private final BorrowRecordRepository borrowRecordRepository;

    public BorrowingService(BookRepository bookRepository, BorrowRecordRepository borrowRecordRepository) {
        this.bookRepository = bookRepository;
        this.borrowRecordRepository = borrowRecordRepository;
    }

    @Transactional
    public BorrowRecordResponse borrowBook(BorrowRequest request) {
        String userId = request.userId().trim();
        Long bookId = request.bookId();

        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id: " + bookId));

        if (borrowRecordRepository.existsByUserIdAndBookIdAndStatus(userId, bookId, BorrowStatus.BORROWED)) {
            throw new BusinessRuleException("User already has an active borrow record for this item.");
        }

        long activeCount = borrowRecordRepository.countByUserIdAndStatus(userId, BorrowStatus.BORROWED);
        if (activeCount >= MAX_ACTIVE_BORROWS_PER_USER) {
            throw new BusinessRuleException("Borrow limit reached (" + MAX_ACTIVE_BORROWS_PER_USER + " items).");
        }

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessRuleException("No available copies left for item: " + book.getTitle());
        }

        book.borrowOne();
        bookRepository.save(book);

        BorrowRecord record = new BorrowRecord(userId, book, DEFAULT_LOAN_DAYS);
        BorrowRecord saved = borrowRecordRepository.save(record);
        return BorrowRecordResponse.from(saved);
    }

    @Transactional
    public BorrowRecordResponse returnBook(Long borrowingId) {
        BorrowRecord record = borrowRecordRepository.findById(borrowingId)
                .orElseThrow(() -> new ResourceNotFoundException("Borrow record not found with id: " + borrowingId));

        if (record.getStatus() == BorrowStatus.RETURNED) {
            throw new BusinessRuleException("Borrow record has already been returned.");
        }

        record.markReturned();
        Book book = record.getBook();
        book.returnOne();

        borrowRecordRepository.save(record);
        bookRepository.save(book);

        return BorrowRecordResponse.from(record);
    }

    @Transactional(readOnly = true)
    public List<BorrowRecordResponse> getCurrentlyBorrowedBooks(String userId) {
        if (userId == null || userId.isBlank()) {
            throw new BusinessRuleException("userId query parameter is required.");
        }
        return borrowRecordRepository.findByUserIdAndStatusOrderByBorrowedAtDesc(userId.trim(), BorrowStatus.BORROWED)
                .stream()
                .map(BorrowRecordResponse::from)
                .toList();
    }
}