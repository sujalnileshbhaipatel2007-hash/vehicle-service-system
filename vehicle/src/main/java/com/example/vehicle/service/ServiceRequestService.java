
package com.example.vehicle.service;

import com.example.vehicle.dto.ServiceRequestResponseDTO;
import com.example.vehicle.entity.Customer;
import com.example.vehicle.entity.Invoice;
import com.example.vehicle.entity.Mechanic;
import com.example.vehicle.entity.ServiceRequest;
import com.example.vehicle.execption.ServiceNotFoundExecption;
import com.example.vehicle.repository.CustomerRepository;
import com.example.vehicle.repository.InvoiceRepository;
import com.example.vehicle.repository.MechanicRepository;
import com.example.vehicle.repository.ServiceRequestRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceRequestService {

    private final ServiceRequestRepository serviceRequestRepository;
    private final CustomerRepository customerRepository;
    private final InvoiceRepository invoiceRepository;
    private final MechanicRepository mechanicRepository;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository , CustomerRepository customerRepository, InvoiceRepository invoiceRepository, MechanicRepository mechanicRepository) {
        this.serviceRequestRepository = serviceRequestRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.mechanicRepository = mechanicRepository;
    }

    // Add service request
    public String addServiceRequest(ServiceRequest serviceRequest) {
        serviceRequestRepository.save(serviceRequest);
        return "Service Request Added Successfully";
    }

    // Update service request
    public String updateServiceRequest(Long id, ServiceRequest updatedRequest) {

        ServiceRequest existingRequest = serviceRequestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Service Request Not Found"));

        existingRequest.setOwnerName(updatedRequest.getOwnerName());
        existingRequest.setVehicleNumber(updatedRequest.getVehicleNumber());
        existingRequest.setVehicleModel(updatedRequest.getVehicleModel());
        existingRequest.setServiceType(updatedRequest.getServiceType());
        existingRequest.setEstimatedCost(updatedRequest.getEstimatedCost());
        existingRequest.setStatus(updatedRequest.getStatus());

        serviceRequestRepository.save(existingRequest);

        return "Service Request Updated Successfully";
    }

    // Get service request by ID
    public ServiceRequest getServiceRequestById(Long id) {
            return serviceRequestRepository.findById(id)
                    .orElseThrow(() ->
                            new ServiceNotFoundExecption("Service Request Not Found with Id : "+id));

    }

    // Get by owner name
    public List<ServiceRequest> getServiceRequestByOwner(String ownerName) {
        return serviceRequestRepository.findByOwnerName(ownerName);
    }

    // Get by status
    public List<ServiceRequest> getServiceRequestByStatus(String status) {
        return serviceRequestRepository.findByStatus(status);
    }

    // Get by estimated cost
    public List<ServiceRequest> getSerivceRequestByCost(double estimatedCost) {
        return serviceRequestRepository.findByEstimatedCostGreaterThan(estimatedCost);
    }

    // Get all service requests
    public List<ServiceRequest> getAllServiceRequests() {
        return serviceRequestRepository.findAll();
    }

    // Get by vehicle number
    public List<ServiceRequest> getServiceRequestByVehicleNumber(String vehicleNumber) {
        return serviceRequestRepository.findByVehicleNumber(vehicleNumber);
    }

    // Sort by estimated cost descending
    public List<ServiceRequest> getServiceRequestByDSC() {
        return serviceRequestRepository.findAllOrderByEstimatedCostDesc();
    }

    // Get by status and cost greater than
    public List<ServiceRequest> getServiceRequestByStatusAndCostGreaterThan(
            String status, double estimatedCost) {
        return serviceRequestRepository
                .getServiceRequestByStatusAndCostGreaterThan(status, estimatedCost);
    }

    // Delete service request
    public String deleteServiceRequest(Long id) {

        ServiceRequest existingRequest = serviceRequestRepository.findById(id)
                .orElseThrow(() ->
                        new RuntimeException("Service Request Not Found"));

        serviceRequestRepository.delete(existingRequest);

        return "Service Request Deleted Successfully";
    }

    public String assignCustomer(Long requestId , Long customerId){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new RuntimeException("Service not Found"));
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new RuntimeException("Customer Not Found"));
        serviceRequest.setCustomer(customer);
        serviceRequestRepository.save(serviceRequest);
        return "Customer Assigned Successfully";
    }

    public String assignInvoice(Long requestId , Long invoice_id){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new RuntimeException("Service Request Not Found"));
        Invoice invoice = invoiceRepository.findById(invoice_id).orElseThrow(() -> new RuntimeException("Invoice Not Found"));
        serviceRequest.setInvoice(invoice);
        serviceRequestRepository.save(serviceRequest);
        return "Invoice Assigned Successfully";
    }

    public String assignMechanic(Long requestId , List<Long> mechanicId){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new RuntimeException("Service Request Not Found"));
        List<Mechanic> mechanic = mechanicRepository.findAllById(mechanicId);
        serviceRequest.setMechanics(mechanic);
        serviceRequestRepository.save(serviceRequest);
        return "Mechanic Assigned Successfully";
    }

    public ServiceRequestResponseDTO getServiceRequestDTO(Long id){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(id).orElseThrow(() -> new RuntimeException("Service Request Not Found"));
        ServiceRequestResponseDTO serviceRequestResponseDTO = new ServiceRequestResponseDTO();
        serviceRequestResponseDTO.setRequestId(serviceRequest.getRequestId());
        serviceRequestResponseDTO.setOwnerName(serviceRequest.getOwnerName());
        serviceRequestResponseDTO.setVehicleNumber(serviceRequest.getVehicleNumber());
        serviceRequestResponseDTO.setStatus(serviceRequest.getStatus());
        serviceRequestResponseDTO.setEstimatedCost(serviceRequest.getEstimatedCost());
        serviceRequestResponseDTO.setServiceType(serviceRequest.getServiceType());
        return serviceRequestResponseDTO;

    }
}
