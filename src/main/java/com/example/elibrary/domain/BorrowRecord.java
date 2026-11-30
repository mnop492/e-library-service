package com.example.elibrary.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Entity
@Table(name = "borrow_records")
public class BorrowRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String userId;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "book_id", nullable = false)
    private Book book;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BorrowStatus status;

    @Column(nullable = false, updatable = false)
    private Instant borrowedAt;

    @Column(nullable = false, updatable = false)
    private Instant dueAt;

    private Instant returnedAt;

    protected BorrowRecord() {
    }

    public BorrowRecord(String userId, Book book, int loanDays) {
        this.userId = userId;
        this.book = book;
        this.status = BorrowStatus.BORROWED;
        this.borrowedAt = Instant.now();
        this.dueAt = this.borrowedAt.plus(loanDays, ChronoUnit.DAYS);
    }

    public void markReturned() {
        if (this.status == BorrowStatus.RETURNED) {
            throw new IllegalStateException("Borrow record already returned: " + this.id);
        }
        this.status = BorrowStatus.RETURNED;
        this.returnedAt = Instant.now();
    }

    public Long getId() {
        return id;
    }

    public String getUserId() {
        return userId;
    }

    public Book getBook() {
        return book;
    }

    public BorrowStatus getStatus() {
        return status;
    }

    public Instant getBorrowedAt() {
        return borrowedAt;
    }

    public Instant getDueAt() {
        return dueAt;
    }

    public Instant getReturnedAt() {
        return returnedAt;
    }
}