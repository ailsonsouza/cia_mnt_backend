package com.ciamnt.backend.dto;

public record AuthResponseDTO(
    Long id,
    String name,
    Long section_id,
    String roleName
) {}
