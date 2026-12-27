package com.example.vehicle.repository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import com.example.vehicle.entity.ServiceRequest;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ServiceRequestRepository extends JpaRepository<ServiceRequest,Long> {

    List<ServiceRequest> findByVehicleNumber(String vehicleNumber);
    List<ServiceRequest> findByOwnerName(String ownerName);

    @Query("SELECT s FROM ServiceRequest s WHERE s.status = :status")
    List<ServiceRequest> findByStatus(@Param("status") String status);

    @Query("SELECT s FROM ServiceRequest s WHERE s.estimatedCost > :estimatedCost")
    List<ServiceRequest> findByEstimatedCostGreaterThan(@Param("estimatedCost") double estimatedCost);

    @Query("SELECT s FROM ServiceRequest s ORDER BY s.estimatedCost DESC")
    List<ServiceRequest> findAllOrderByEstimatedCostDesc();

    @Query("SELECT s FROM ServiceRequest s WHERE s.status = :status AND s.estimatedCost > :estimatedCost")
    List<ServiceRequest> getServiceRequestByStatusAndCostGreaterThan(@Param("status") String status, @Param("estimatedCost") double estimatedCost);


    @Query("SELECT COALESCE(MAX(s.requestId), 0) FROM ServiceRequest s")
    Long findMaxRequestId();

    boolean existsByInvoice_InvoiceId(Long invoiceId);
}
