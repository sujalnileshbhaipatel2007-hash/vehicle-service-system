package com.example.vehicle.service;

import com.example.vehicle.execption.ServiceNotFoundExecption;
import com.example.vehicle.dto.MechanicResponseDTO;
import com.example.vehicle.entity.Mechanic;
import com.example.vehicle.repository.MechanicRepository;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class MechanicService {

    private final MechanicRepository mechanicRepository;
    public MechanicService(MechanicRepository mechanicRepository) {
        this.mechanicRepository = mechanicRepository;
    }

    public String addMechanic(Mechanic mechanic){
        mechanic.setMechanicId(null); // never overwrite an existing record on create
        mechanicRepository.save(mechanic);
        return "mechanic added";
    }

    public List<Mechanic> getAllMechanic(){
        return mechanicRepository.findAll();
    }

    public Mechanic getMechanicById(Long mechanicId){
        return mechanicRepository.findById(mechanicId).orElseThrow(() -> new ServiceNotFoundExecption("Mechanic not found"));
    }

    public String updateMechanicDetail(Long mechanicId, Mechanic updatedMechanic){
        Mechanic mechanic = mechanicRepository.findById(mechanicId).orElseThrow(() -> new ServiceNotFoundExecption("Mechanic not found"));
        mechanic.setMechanicName(updatedMechanic.getMechanicName());
        mechanic.setExperience(updatedMechanic.getExperience());
        mechanic.setSpecialization(updatedMechanic.getSpecialization());
        mechanicRepository.save(mechanic);
        return "mechanic updated";
    }

    public List<MechanicResponseDTO> getAllMechanicResponseDTO(){
        List<Mechanic> mechanics = mechanicRepository.findAll();
        List<MechanicResponseDTO> mechanicResponseDTOs = new ArrayList<>();
        for(Mechanic mechanic:mechanics){
            MechanicResponseDTO mechanicResponseDTO = new MechanicResponseDTO();
            mechanicResponseDTO.setMechanicName(mechanic.getMechanicName());
            mechanicResponseDTO.setMechanicId(mechanic.getMechanicId());
            mechanicResponseDTO.setSpecialization(mechanic.getSpecialization());
            mechanicResponseDTOs.add(mechanicResponseDTO);
        }
        return mechanicResponseDTOs;
    }

    public String deleteMechanic(Long mechanicId) {
        mechanicRepository.delete(getMechanicById(mechanicId));
        return "mechanic deleted";
    }
}
