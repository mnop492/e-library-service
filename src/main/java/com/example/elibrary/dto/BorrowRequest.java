package com.example.elibrary.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(
        @NotBlank(message = "userId is required")
        String userId,

        @NotNull(message = "bookId is required")
        Long bookId
) {
}