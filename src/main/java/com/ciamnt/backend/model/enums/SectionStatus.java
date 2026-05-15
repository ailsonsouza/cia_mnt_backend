package com.ciamnt.backend.model.enums;

import lombok.Getter;

@Getter
public enum SectionStatus {
    ACTIVE("Ativo"),
    INACTIVE("Inativo");

    private final String displayValue;

    // Construtor do Enum
    SectionStatus(String displayValue) {
        this.displayValue = displayValue;
    }
}