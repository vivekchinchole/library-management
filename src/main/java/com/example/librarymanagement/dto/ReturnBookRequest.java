package com.example.librarymanagement.dto;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
class ReturnBookRequest {
    @NotNull(message = "Return date is required")
    private LocalDate returnDate;

    private String remarks;
}
