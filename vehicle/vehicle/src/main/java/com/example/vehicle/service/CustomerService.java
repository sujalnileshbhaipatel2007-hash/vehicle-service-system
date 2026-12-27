package com.example.vehicle.service;

import com.example.vehicle.execption.ServiceNotFoundExecption;
import com.example.vehicle.dto.CustomerRequestDTO;
import com.example.vehicle.dto.CustomerResponseDTO;
import com.example.vehicle.entity.Customer;
import com.example.vehicle.repository.CustomerRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    public CustomerService(CustomerRepository customerRepository) {
        this.customerRepository = customerRepository;
    }

    public String addCustomer(Customer customer) {
        customerRepository.save(customer);
        return "Customer added successfully";
    }

    public List<Customer> getCustomers() {
        return customerRepository.findAll();
    }

    public String addCustomers(CustomerRequestDTO customerRequestDTO) {
        Customer customer = new Customer();
        customer.setCustomerName(customerRequestDTO.getCustomerName());
        customer.setPhoneNumber(customerRequestDTO.getPhoneNumber());
        customerRepository.save(customer);
        return "Customer added successfully";
    }

    public List<CustomerResponseDTO> getAllDTOCustomer(){
        List<Customer> customers = customerRepository.findAll();
        List<CustomerResponseDTO> customerResponseDTOList = new ArrayList<>();
        for (Customer customer : customers) {
            CustomerResponseDTO customerResponseDTO = new CustomerResponseDTO();
            customerResponseDTO.setCustomerId(customer.getCustomerId());
            customerResponseDTO.setCustomerName(customer.getCustomerName());
            customerResponseDTO.setPhoneNumber(customer.getPhoneNumber());
            customerResponseDTOList.add(customerResponseDTO);
        }
        return customerResponseDTOList;

    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ServiceNotFoundExecption("Customer not found with id " + id));
    }

    public String updateCustomer(Long id, CustomerRequestDTO dto) {
        Customer customer = getCustomer(id);
        customer.setCustomerName(dto.getCustomerName());
        customer.setPhoneNumber(dto.getPhoneNumber());
        customerRepository.save(customer);
        return "Customer updated successfully";
    }

    public String deleteCustomer(Long id) {
        customerRepository.delete(getCustomer(id));
        return "Customer deleted successfully";
    }
}
