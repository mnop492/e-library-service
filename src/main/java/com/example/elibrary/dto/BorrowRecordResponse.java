package com.example.elibrary.dto;

import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.domain.BorrowStatus;
import java.time.Instant;

public record BorrowRecordResponse(
        Long id,
        String userId,
        Long bookId,
        String bookTitle,
        BorrowStatus status,
        Instant borrowedAt,
        Instant dueAt,
        Instant returnedAt
) {
    public static BorrowRecordResponse from(BorrowRecord record) {
        return new BorrowRecordResponse(
                record.getId(),
                record.getUserId(),
                record.getBook().getId(),
                record.getBook().getTitle(),
                record.getStatus(),
                record.getBorrowedAt(),
                record.getDueAt(),
                record.getReturnedAt()
        );
    }
}