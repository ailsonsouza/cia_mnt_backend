package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.SectionDTO;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Order;
import com.ciamnt.backend.service.SectionService;
import com.ciamnt.backend.service.OrderService;

import jakarta.validation.Valid;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/sections")
@CrossOrigin(origins = "*") // Permite que o seu React acesse a API sem erro de CORS
public class SectionController {

    @Autowired
    private SectionService sectionService;

    @Autowired
    private OrderService orderService;

    @GetMapping
    public ResponseEntity<List<SectionDTO>> getAllSections() {
        List<Section> sections = sectionService.findAll();
        List<Order> orders = orderService.findAll();

        List<SectionDTO> dtos = sections.stream()
                .map(sec -> new SectionDTO(sec, orders))
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/active")
    public ResponseEntity<List<SectionDTO>> getActiveSections() {
        List<Section> sections = sectionService.findActiveSections();
        List<Order> orders = orderService.findAll();

        List<SectionDTO> dtos = sections.stream()
                .map(sec -> new SectionDTO(sec, orders))
                .toList();

        return ResponseEntity.ok(dtos);
    }

    @GetMapping("/{id}")
    public ResponseEntity<SectionDTO> getSectionById(@PathVariable Long id) {
        Section section = sectionService.findById(id);
        List<Order> orders = orderService.findAll();

        return ResponseEntity.ok(new SectionDTO(section, orders));
    }

    @PostMapping
    public ResponseEntity<SectionDTO> createSection(@Valid @RequestBody Section section) {
        Section createdSection = sectionService.create(section);
        List<Order> orders = orderService.findAll();

        return new ResponseEntity<>(new SectionDTO(createdSection, orders), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<SectionDTO> updateSection(@PathVariable Long id, @RequestBody Section sectionDetails) {
        Section updatedSection = sectionService.update(id, sectionDetails);
        List<Order> orders = orderService.findAll();

        return ResponseEntity.ok(new SectionDTO(updatedSection, orders));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSection(@PathVariable Long id) {
        sectionService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
