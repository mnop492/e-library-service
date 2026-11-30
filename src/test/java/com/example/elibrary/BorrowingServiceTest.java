package com.example.elibrary;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.domain.BorrowStatus;
import com.example.elibrary.domain.ItemType;
import com.example.elibrary.dto.BorrowRecordResponse;
import com.example.elibrary.dto.BorrowRequest;
import com.example.elibrary.exception.BusinessRuleException;
import com.example.elibrary.exception.ResourceNotFoundException;
import com.example.elibrary.repository.BookRepository;
import com.example.elibrary.repository.BorrowRecordRepository;
import com.example.elibrary.service.BorrowingService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class BorrowingServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private BorrowRecordRepository borrowRecordRepository;

    @InjectMocks
    private BorrowingService borrowingService;

    private Book sampleBook;

    @BeforeEach
    void setUp() {
        sampleBook = new Book("Clean Architecture", "Robert C. Martin", ItemType.BOOK, "978-0134494166", 2);
    }

    @Test
    void borrowBook_successDecrementsAvailableCopiesAndCreatesActiveRecord() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(borrowRecordRepository.existsByUserIdAndBookIdAndStatus("user-1", 1L, BorrowStatus.BORROWED)).thenReturn(false);
        when(borrowRecordRepository.countByUserIdAndStatus("user-1", BorrowStatus.BORROWED)).thenReturn(0L);
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowRecordResponse response = borrowingService.borrowBook(new BorrowRequest("user-1", 1L));

        assertEquals("user-1", response.userId());
        assertEquals(BorrowStatus.BORROWED, response.status());
        assertEquals(1, sampleBook.getAvailableCopies());
        verify(borrowRecordRepository).save(any(BorrowRecord.class));
    }

    @Test
    void borrowBook_whenDuplicateActiveBorrow_throwsBusinessRuleException() {
        when(bookRepository.findById(1L)).thenReturn(Optional.of(sampleBook));
        when(borrowRecordRepository.existsByUserIdAndBookIdAndStatus("user-1", 1L, BorrowStatus.BORROWED)).thenReturn(true);

        assertThrows(BusinessRuleException.class, () -> borrowingService.borrowBook(new BorrowRequest("user-1", 1L)));
        verify(borrowRecordRepository, never()).save(any());
    }

    @Test
    void borrowBook_whenBookNotFound_throwsResourceNotFoundException() {
        when(bookRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> borrowingService.borrowBook(new BorrowRequest("user-1", 99L)));
    }

    @Test
    void returnBook_successUpdatesStatusAndRestoresCopy() {
        sampleBook.borrowOne(); // availableCopies becomes 1
        BorrowRecord record = new BorrowRecord("user-1", sampleBook, 14);
        when(borrowRecordRepository.findById(10L)).thenReturn(Optional.of(record));
        when(borrowRecordRepository.save(any(BorrowRecord.class))).thenAnswer(inv -> inv.getArgument(0));
        when(bookRepository.save(any(Book.class))).thenAnswer(inv -> inv.getArgument(0));

        BorrowRecordResponse response = borrowingService.returnBook(10L);

        assertEquals(BorrowStatus.RETURNED, response.status());
        assertNotNull(response.returnedAt());
        assertEquals(2, sampleBook.getAvailableCopies());
    }

    @Test
    void getCurrentlyBorrowedBooks_returnsActiveRecords() {
        BorrowRecord record = new BorrowRecord("user-1", sampleBook, 14);
        when(borrowRecordRepository.findByUserIdAndStatusOrderByBorrowedAtDesc("user-1", BorrowStatus.BORROWED))
                .thenReturn(List.of(record));

        List<BorrowRecordResponse> result = borrowingService.getCurrentlyBorrowedBooks("user-1");

        assertEquals(1, result.size());
        assertEquals("Clean Architecture", result.get(0).bookTitle());
    }
}