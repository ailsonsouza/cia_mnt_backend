package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.TechnicianDTO;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.service.TechnicianService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/technicians")
@CrossOrigin(origins = "*")
public class TechnicianController {

    @Autowired
    private TechnicianService technicianService;

    @GetMapping
    public List<TechnicianDTO> getAll(@RequestParam(required = false) Long sectionId) {
        List<Technician> technicians = (sectionId != null)
                ? technicianService.findBySection(sectionId)
                : technicianService.findAll();

        return technicians.stream()
                .map(TechnicianDTO::new)
                .toList();
    }

    @PostMapping
    public ResponseEntity<TechnicianDTO> create(@RequestBody Map<String, Object> payload) {
        Technician technician = new Technician();
        technician.setName((String) payload.get("name"));
        
        Long sectionId = Long.valueOf(payload.get("section_id").toString());
        Technician savedTechnician = technicianService.create(technician, sectionId);
        
        return new ResponseEntity<>(new TechnicianDTO(savedTechnician), HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<TechnicianDTO> getById(@PathVariable Long id) {
        Technician technician = technicianService.findById(id);
        return ResponseEntity.ok(new TechnicianDTO(technician));
    }

    @PatchMapping("/{id}")
    public ResponseEntity<TechnicianDTO> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        Technician technician = new Technician();
        technician.setName((String) payload.get("name"));
        
        Long sectionId = Long.valueOf(payload.get("section_id").toString());
        Technician updatedTechnician = technicianService.update(id, technician, sectionId);
        
        return ResponseEntity.ok(new TechnicianDTO(updatedTechnician));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        technicianService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
