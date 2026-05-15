package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.OrderResponseDTO;
import com.ciamnt.backend.service.OrderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/orders")
@CrossOrigin(origins = "*")
public class OrderController {

    @Autowired
    private OrderService orderService;

    @GetMapping
    public List<OrderResponseDTO> getAll() {
        return orderService.findAll().stream()
                .map(OrderResponseDTO::new)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> getById(@PathVariable Long id) {
        return ResponseEntity.ok(new OrderResponseDTO(orderService.findById(id)));
    }

    @PostMapping
    public ResponseEntity<OrderResponseDTO> create(@RequestBody Map<String, Object> payload) {
        return new ResponseEntity<>(new OrderResponseDTO(orderService.create(payload)), HttpStatus.CREATED);
    }

    @PatchMapping("/{id}")
    public ResponseEntity<OrderResponseDTO> update(@PathVariable Long id, @RequestBody Map<String, Object> payload) {
        return ResponseEntity.ok(new OrderResponseDTO(orderService.update(id, payload)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        orderService.delete(id);
        return ResponseEntity.noContent().build();
    }
}
