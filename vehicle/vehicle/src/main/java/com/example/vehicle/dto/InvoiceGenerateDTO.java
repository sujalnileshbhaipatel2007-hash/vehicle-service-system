package com.example.vehicle.dto;

/** Both fields are optional: amount defaults to the estimated cost, paymentStatus to UNPAID. */
public record InvoiceGenerateDTO(
        @jakarta.validation.constraints.Positive(message = "Amount must be greater than zero") Double amount,
        String paymentStatus) {
}
