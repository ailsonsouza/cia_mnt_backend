package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.RoleDTO;
import com.ciamnt.backend.model.enums.Role;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Arrays;
import java.util.List;

@RestController
@RequestMapping("/api/roles")
@CrossOrigin(origins = "*")
public class RoleController {

    @GetMapping
    public List<RoleDTO> getAllRoles() {
        return Arrays.stream(Role.values())
                .map(RoleDTO::new)
                .toList();
    }
}
