package com.example.vehicle.controller;

import com.example.vehicle.dto.MechanicResponseDTO;
import com.example.vehicle.entity.Mechanic;
import com.example.vehicle.service.MechanicService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/mechanic")
public class MechanicController {

    private final MechanicService mechanicService;
    public MechanicController(MechanicService mechanicService) {
        this.mechanicService = mechanicService;
    }

    @PostMapping
    public String addMechanic(@RequestBody Mechanic mechanic){
        return mechanicService.addMechanic(mechanic);
    }

    @GetMapping
    public List<Mechanic> getAllMechanic(){
        return mechanicService.getAllMechanic();
    }

    @GetMapping("/{mechanicId}")
    public Mechanic getMechanicById(@PathVariable Long mechanicId){
        return mechanicService.getMechanicById(mechanicId);
    }

    @PutMapping("/{mechanicId}")
    public String updateMechanicDetail(@PathVariable Long mechanicId, @RequestBody Mechanic mechanic){
        return mechanicService.updateMechanicDetail(mechanicId, mechanic);
    }

    @GetMapping("/dto")
    public List<MechanicResponseDTO> getAllMechanicResponse(){
        return mechanicService.getAllMechanicResponseDTO();
    }
}
