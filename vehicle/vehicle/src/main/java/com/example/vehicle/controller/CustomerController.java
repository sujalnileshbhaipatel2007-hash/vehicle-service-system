package com.example.vehicle.controller;

import org.springframework.web.bind.annotation.*;
import com.example.vehicle.dto.CustomerRequestDTO;
import com.example.vehicle.dto.CustomerResponseDTO;
import com.example.vehicle.entity.Customer;
import com.example.vehicle.service.CustomerService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/customer")
public class CustomerController {

    private final CustomerService customerService;
    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

//    @PostMapping
//    public String addCustomer(@RequestBody Customer customer) {
//        return customerService.addCustomer(customer);
//    }

    @GetMapping
    public List<Customer> getAllCustomers() {
        return customerService.getCustomers();
    }

    @PostMapping
    public String addCustomer(@Valid @RequestBody CustomerRequestDTO customerRequestDTO) {
        return customerService.addCustomers(customerRequestDTO);
    }

    @GetMapping("/dto")
    public List<CustomerResponseDTO> getAllCustomerResponseDTO() {
        return customerService.getAllDTOCustomer();
    }

    @GetMapping("/{customerId}")
    public Customer getCustomer(@PathVariable Long customerId) {
        return customerService.getCustomer(customerId);
    }

    @PutMapping("/{customerId}")
    public String updateCustomer(@PathVariable Long customerId, @Valid @RequestBody CustomerRequestDTO dto) {
        return customerService.updateCustomer(customerId, dto);
    }

    @DeleteMapping("/{customerId}")
    public String deleteCustomer(@PathVariable Long customerId) {
        return customerService.deleteCustomer(customerId);
    }

}
