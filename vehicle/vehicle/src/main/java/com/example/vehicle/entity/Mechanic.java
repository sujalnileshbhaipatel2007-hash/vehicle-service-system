package com.example.vehicle.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "mechanics")
public class Mechanic {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long mechanicId;

    @jakarta.validation.constraints.NotBlank(message = "Mechanic name is required")
    private String mechanicName;
    @jakarta.validation.constraints.NotBlank(message = "Specialization is required")
    private String specialization;
    @jakarta.validation.constraints.Min(value = 0, message = "Experience cannot be negative")
    @jakarta.validation.constraints.Max(value = 60, message = "Experience cannot exceed 60 years")
    private int experience;

    @ManyToMany(mappedBy = "mechanics")
    @JsonIgnore
    private List<ServiceRequest>  serviceRequests = new ArrayList<>();

    public Mechanic() {
    }

    public Mechanic(String mechanicName, String specialization, int experience) {
        this.mechanicName = mechanicName;
        this.specialization = specialization;
        this.experience = experience;
    }

    public Long getMechanicId() {
        return mechanicId;
    }

    public void setMechanicId(Long mechanicId) {
        this.mechanicId = mechanicId;
    }

    public String getMechanicName() {
        return mechanicName;
    }

    public void setMechanicName(String mechanicName) {
        this.mechanicName = mechanicName;
    }

    public String getSpecialization() {
        return specialization;
    }

    public void setSpecialization(String specialization) {
        this.specialization = specialization;
    }

    public int getExperience() {
        return experience;
    }

    public void setExperience(int experience) {
        this.experience = experience;
    }

    public List<ServiceRequest> getServiceRequests() {
        return serviceRequests;
    }

    public void setServiceRequests(List<ServiceRequest> serviceRequests) {
        this.serviceRequests = serviceRequests;
    }
}
