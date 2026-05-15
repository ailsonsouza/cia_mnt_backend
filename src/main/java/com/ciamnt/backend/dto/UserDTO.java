package com.ciamnt.backend.dto;

import com.ciamnt.backend.model.User;

public record UserDTO(
    Long id,
    String name,
    Long section_id,
    Long level_id
) {
    public UserDTO(User user) {
        this(
            user.getId(),
            user.getName(),
            user.getSection() != null ? user.getSection().getId() : null,
            user.getRole() != null ? user.getRole().getId() : null
        );
    }
}
