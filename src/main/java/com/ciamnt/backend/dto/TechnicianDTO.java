package com.ciamnt.backend.dto;

import com.ciamnt.backend.model.Technician;
import lombok.Getter;

@Getter
public class TechnicianDTO {
    private Long id;
    private String name;
    private Long section_id; // Exatamente como o React espera

    public TechnicianDTO(Technician technician) {
        this.id = technician.getId();
        this.name = technician.getName();
        this.section_id = technician.getSection() != null ? technician.getSection().getId() : null;
    }
}
