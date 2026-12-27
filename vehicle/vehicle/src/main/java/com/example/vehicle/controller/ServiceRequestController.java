package com.example.vehicle.controller;
import com.example.vehicle.dto.ServiceRequestResponseDTO;
import com.example.vehicle.entity.ServiceRequest;
import com.example.vehicle.service.ServiceRequestService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;
import java.util.List;

@RestController
@RequestMapping("/service")
public class ServiceRequestController {

    private ServiceRequestService serviceRequestService;
    public ServiceRequestController(ServiceRequestService serviceRequestService) {
        this.serviceRequestService = serviceRequestService;
    }

    @PostMapping
    public String addServiceRequest(@Valid @RequestBody ServiceRequest serviceRequest){
        return serviceRequestService.addServiceRequest(serviceRequest);
    }

    @PutMapping("/{id}")
    public String updateServiceRequest(@PathVariable long id , @Valid @RequestBody ServiceRequest serviceRequest){
        return serviceRequestService.updateServiceRequest(id,serviceRequest);
    }

    @GetMapping("/{id}")
    public ResponseEntity<ServiceRequest> getServiceRequestById(@PathVariable Long id){
        return ResponseEntity.ok(serviceRequestService.getServiceRequestById(id));
    }

    @GetMapping("/owner")
    public List<ServiceRequest> getServiceRequestByOwner(@RequestParam String ownerName){
        return serviceRequestService.getServiceRequestByOwner(ownerName);
    }

    @GetMapping("/status")
    public List<ServiceRequest> getServiceRequestByStatus(@RequestParam String status){
        return serviceRequestService.getServiceRequestByStatus(status);
    }

    @GetMapping("/cost")
    public List<ServiceRequest> getServiceRequestByCost(@RequestParam double estimatedCost){
        return serviceRequestService.getSerivceRequestByCost(estimatedCost);
    }

    @GetMapping
    public List<ServiceRequest> getAllServiceRequests(){
        return serviceRequestService.getAllServiceRequests();
    }

    @GetMapping("/number")
    public List<ServiceRequest> getServiceRequestsByVehicleNumber(@RequestParam String vehicleNumber){
        return serviceRequestService.getServiceRequestByVehicleNumber(vehicleNumber);
    }

    @GetMapping("/DSC")
    public List<ServiceRequest> getServiceRequestByDSC() {
        return serviceRequestService.getServiceRequestByDSC();
    }

    @GetMapping("/status/cost")
    public List<ServiceRequest> getServiceRequestByStatusAndCostGreaterThan(@RequestParam String status, @RequestParam double estimatedCost){
        return serviceRequestService.getServiceRequestByStatusAndCostGreaterThan(status, estimatedCost);
    }

    @DeleteMapping("/{id}")
    public String deleteServiceRequestById(@PathVariable Long id){
        return serviceRequestService.deleteServiceRequest(id);
    }

    @PutMapping("/{requestId}/customer/{customerId}")
    public String assignCustomer(@PathVariable Long requestId , @PathVariable Long customerId){
        return serviceRequestService.assignCustomer(requestId,customerId);
    }

    @PutMapping("/{requestId}/invoice/{invoiceId}")
    public String assignInvoice(@PathVariable Long requestId , @PathVariable Long invoiceId){
        return serviceRequestService.assignInvoice(requestId,invoiceId);
    }

    @PutMapping("/{requestId}/mechanics")
    public String assignMechanic(@PathVariable Long requestId, @RequestBody List<Long> mechanicIds){
        return serviceRequestService.assignMechanic(requestId,mechanicIds);
    }

    @GetMapping("/dto/{Id}")
    public ServiceRequestResponseDTO getServiceRequestResponseDTO(@PathVariable Long Id){
        return serviceRequestService.getServiceRequestDTO(Id);
    }

    @PutMapping("/{id}/status")
    public String updateStatus(@PathVariable Long id, @Valid @RequestBody com.example.vehicle.dto.StatusUpdateDTO body){
        return serviceRequestService.updateStatus(id, body.status());
    }

    @PostMapping("/{id}/invoice")
    public com.example.vehicle.entity.Invoice generateInvoice(@PathVariable Long id,
            @Valid @RequestBody com.example.vehicle.dto.InvoiceGenerateDTO body){
        return serviceRequestService.generateInvoice(id, body.amount(), body.paymentStatus());
    }

}
