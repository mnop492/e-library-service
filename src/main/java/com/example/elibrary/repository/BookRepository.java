package com.example.elibrary.repository;

import com.example.elibrary.domain.Book;
import com.example.elibrary.domain.ItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;

public interface BookRepository extends JpaRepository<Book, Long> {

    Optional<Book> findByIdentifier(String identifier);

    @Query("""
            SELECT b FROM Book b
            WHERE (:type IS NULL OR b.type = :type)
              AND (
                :keyword IS NULL OR :keyword = '' OR
                LOWER(b.title) LIKE LOWER(CONCAT('%', :keyword, '%')) OR
                LOWER(b.author) LIKE LOWER(CONCAT('%', :keyword, '%'))
              )
            """)
    Page<Book> searchBooks(
            @Param("type") ItemType type,
            @Param("keyword") String keyword,
            Pageable pageable
    );
}