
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
    private final InvoiceService invoiceService;

    public ServiceRequestService(ServiceRequestRepository serviceRequestRepository , CustomerRepository customerRepository, InvoiceRepository invoiceRepository, MechanicRepository mechanicRepository, InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
        this.serviceRequestRepository = serviceRequestRepository;
        this.customerRepository = customerRepository;
        this.invoiceRepository = invoiceRepository;
        this.mechanicRepository = mechanicRepository;
    }

    // Add service request
    // synchronized: ids are not database-generated, so allocation must not overlap (single instance only)
    public synchronized String addServiceRequest(ServiceRequest serviceRequest) {
        if (serviceRequest.getRequestId() == null) {
            serviceRequest.setRequestId(serviceRequestRepository.findMaxRequestId() + 1);
        } else if (serviceRequestRepository.existsById(serviceRequest.getRequestId())) {
            throw conflict("Service request id already exists");
        }
        String status = normalize(serviceRequest.getStatus(), "PENDING");
        if (!status.equals("PENDING")) {
            throw badRequest("New service requests start as PENDING");
        }
        serviceRequest.setStatus(status);
        if (serviceRequest.getCustomer() != null) {
            Long customerId = serviceRequest.getCustomer().getCustomerId();
            if (customerId == null) throw badRequest("customer.customerId is required");
            serviceRequest.setCustomer(customerRepository.findById(customerId)
                    .orElseThrow(() -> new ServiceNotFoundExecption("Customer Not Found")));
        }
        // Mechanics and invoices are linked only through their admin endpoints
        serviceRequest.setMechanics(new java.util.ArrayList<>());
        serviceRequest.setInvoice(null);
        serviceRequestRepository.save(serviceRequest);
        return "Service Request Added Successfully";
    }

    // Update service request
    public String updateServiceRequest(Long id, ServiceRequest updatedRequest) {

        ServiceRequest existingRequest = serviceRequestRepository.findById(id)
                .orElseThrow(() ->
                        new ServiceNotFoundExecption("Service Request Not Found"));

        existingRequest.setOwnerName(updatedRequest.getOwnerName());
        existingRequest.setVehicleNumber(updatedRequest.getVehicleNumber());
        existingRequest.setVehicleModel(updatedRequest.getVehicleModel());
        existingRequest.setServiceType(updatedRequest.getServiceType());
        existingRequest.setEstimatedCost(updatedRequest.getEstimatedCost());
        changeStatus(existingRequest, updatedRequest.getStatus());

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
                        new ServiceNotFoundExecption("Service Request Not Found"));

        if (existingRequest.getInvoice() != null) throw conflict("An invoiced request cannot be deleted");
        serviceRequestRepository.delete(existingRequest);

        return "Service Request Deleted Successfully";
    }

    public String assignCustomer(Long requestId , Long customerId){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new ServiceNotFoundExecption("Service not Found"));
        Customer customer = customerRepository.findById(customerId).orElseThrow(() -> new ServiceNotFoundExecption("Customer Not Found"));
        serviceRequest.setCustomer(customer);
        serviceRequestRepository.save(serviceRequest);
        return "Customer Assigned Successfully";
    }

    public String assignInvoice(Long requestId , Long invoice_id){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new ServiceNotFoundExecption("Service Request Not Found"));
        Invoice invoice = invoiceRepository.findById(invoice_id).orElseThrow(() -> new ServiceNotFoundExecption("Invoice Not Found"));
        if (serviceRequest.getInvoice() != null || serviceRequestRepository.existsByInvoice_InvoiceId(invoice_id)) {
            throw conflict("The request or the invoice is already linked");
        }
        serviceRequest.setInvoice(invoice);
        serviceRequestRepository.save(serviceRequest);
        return "Invoice Assigned Successfully";
    }

    public String assignMechanic(Long requestId , List<Long> mechanicId){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(requestId).orElseThrow(() -> new ServiceNotFoundExecption("Service Request Not Found"));
        List<Mechanic> mechanic = mechanicRepository.findAllById(mechanicId);
        if (mechanic.size() != new java.util.HashSet<>(mechanicId).size()) {
            throw new ServiceNotFoundExecption("One or more mechanics were not found");
        }
        if (isClosed(serviceRequest.getStatus())) throw conflict("This request is closed");
        serviceRequest.setMechanics(mechanic);
        String status = normalize(serviceRequest.getStatus(), "PENDING");
        if (status.equals("PENDING") && !mechanic.isEmpty()) serviceRequest.setStatus("ASSIGNED");
        if (status.equals("ASSIGNED") && mechanic.isEmpty()) serviceRequest.setStatus("PENDING");
        serviceRequestRepository.save(serviceRequest);
        return "Mechanic Assigned Successfully";
    }

    public ServiceRequestResponseDTO getServiceRequestDTO(Long id){
        ServiceRequest serviceRequest = serviceRequestRepository.findById(id).orElseThrow(() -> new ServiceNotFoundExecption("Service Request Not Found"));
        ServiceRequestResponseDTO serviceRequestResponseDTO = new ServiceRequestResponseDTO();
        serviceRequestResponseDTO.setRequestId(serviceRequest.getRequestId());
        serviceRequestResponseDTO.setOwnerName(serviceRequest.getOwnerName());
        serviceRequestResponseDTO.setVehicleNumber(serviceRequest.getVehicleNumber());
        serviceRequestResponseDTO.setStatus(serviceRequest.getStatus());
        serviceRequestResponseDTO.setEstimatedCost(serviceRequest.getEstimatedCost());
        serviceRequestResponseDTO.setServiceType(serviceRequest.getServiceType());
        return serviceRequestResponseDTO;

    }

    public String updateStatus(Long id, String status) {
        ServiceRequest request = getServiceRequestById(id);
        changeStatus(request, status);
        serviceRequestRepository.save(request);
        return "Status Updated Successfully";
    }

    @org.springframework.transaction.annotation.Transactional
    public synchronized Invoice generateInvoice(Long requestId, Double amount, String paymentStatus) {
        ServiceRequest request = getServiceRequestById(requestId);
        if (request.getInvoice() != null) throw conflict("This request already has an invoice");
        if (!"COMPLETED".equals(normalize(request.getStatus(), ""))) {
            throw conflict("Complete the service before generating an invoice");
        }
        Invoice invoice = new Invoice();
        invoice.setAmount(amount != null ? amount : request.getEstimatedCost());
        invoice.setPaymentStatus(paymentStatus);
        invoiceService.prepare(invoice);
        request.setInvoice(invoiceRepository.save(invoice));
        serviceRequestRepository.save(request);
        return invoice;
    }

    private static final java.util.Map<String, java.util.Set<String>> TRANSITIONS = java.util.Map.of(
            "PENDING", java.util.Set.of("ASSIGNED", "IN_PROGRESS", "CANCELLED"),
            "ASSIGNED", java.util.Set.of("PENDING", "IN_PROGRESS", "CANCELLED"),
            "IN_PROGRESS", java.util.Set.of("COMPLETED", "CANCELLED"),
            "COMPLETED", java.util.Set.of(),
            "CANCELLED", java.util.Set.of());

    /** Rows saved before this rule may hold free text; those can move to any valid status. */
    private void changeStatus(ServiceRequest request, String requested) {
        String current = normalize(request.getStatus(), "PENDING");
        String next = normalize(requested, current);
        if (next.equals(current)) return;
        if (!TRANSITIONS.containsKey(next)) throw badRequest("Unknown status: " + requested);
        if (TRANSITIONS.containsKey(current) && !TRANSITIONS.get(current).contains(next)) {
            throw conflict("Cannot move from " + current + " to " + next);
        }
        request.setStatus(next);
    }

    private static boolean isClosed(String status) {
        String s = normalize(status, "");
        return s.equals("COMPLETED") || s.equals("CANCELLED");
    }

    private static String normalize(String status, String fallback) {
        return status == null || status.isBlank() ? fallback : status.trim().toUpperCase().replace(' ', '_');
    }

    private static org.springframework.web.server.ResponseStatusException conflict(String message) {
        return new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.CONFLICT, message);
    }

    private static org.springframework.web.server.ResponseStatusException badRequest(String message) {
        return new org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.BAD_REQUEST, message);
    }
}
