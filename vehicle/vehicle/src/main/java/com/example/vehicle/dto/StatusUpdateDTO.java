package com.example.vehicle.dto;

public record StatusUpdateDTO(@jakarta.validation.constraints.NotBlank(message = "Status is required") String status) {
}
