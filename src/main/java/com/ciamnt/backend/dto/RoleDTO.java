package com.ciamnt.backend.dto;

import com.ciamnt.backend.model.enums.Role;

public record RoleDTO(
    Long id,
    String name,
    String description
) {
    public RoleDTO(Role role) {
        this(role.getId(), role.name(), role.getDescription());
    }
}
