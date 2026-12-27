package com.example.vehicle.dto;

import jakarta.validation.constraints.NotBlank;

public class CustomerRequestDTO {

    @NotBlank
    private String customerName;

    @NotBlank
    private String phoneNumber;

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getPhoneNumber() {
        return phoneNumber;
    }

    public void setPhoneNumber(String phoneNumber) {
        this.phoneNumber = phoneNumber;
    }
}
