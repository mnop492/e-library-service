package com.example.elibrary.domain;

import jakarta.persistence.*;

@Entity
@Table(name = "books")
public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String author;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ItemType type;

    @Column(nullable = false, unique = true, length = 50)
    private String identifier; // ISBN or ISSN

    @Column(nullable = false)
    private int totalCopies;

    @Column(nullable = false)
    private int availableCopies;

    @Version
    private Long version;

    protected Book() {
    }

    public Book(String title, String author, ItemType type, String identifier, int totalCopies) {
        this.title = title;
        this.author = author;
        this.type = type;
        this.identifier = identifier;
        this.totalCopies = totalCopies;
        this.availableCopies = totalCopies;
    }

    public void borrowOne() {
        if (this.availableCopies <= 0) {
            throw new IllegalStateException("No available copies for book: " + this.title);
        }
        this.availableCopies -= 1;
    }

    public void returnOne() {
        if (this.availableCopies >= this.totalCopies) {
            throw new IllegalStateException("Available copies already at total capacity for book: " + this.title);
        }
        this.availableCopies += 1;
    }

    public Long getId() {
        return id;
    }

    public String getTitle() {
        return title;
    }

    public String getAuthor() {
        return author;
    }

    public ItemType getType() {
        return type;
    }

    public String getIdentifier() {
        return identifier;
    }

    public int getTotalCopies() {
        return totalCopies;
    }

    public int getAvailableCopies() {
        return availableCopies;
    }

    public Long getVersion() {
        return version;
    }
}