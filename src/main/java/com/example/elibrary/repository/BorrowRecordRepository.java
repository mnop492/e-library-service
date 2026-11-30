package com.example.elibrary.repository;

import com.example.elibrary.domain.BorrowRecord;
import com.example.elibrary.domain.BorrowStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface BorrowRecordRepository extends JpaRepository<BorrowRecord, Long> {

    List<BorrowRecord> findByUserIdAndStatusOrderByBorrowedAtDesc(String userId, BorrowStatus status);

    long countByUserIdAndStatus(String userId, BorrowStatus status);

    boolean existsByUserIdAndBookIdAndStatus(String userId, Long bookId, BorrowStatus status);
}