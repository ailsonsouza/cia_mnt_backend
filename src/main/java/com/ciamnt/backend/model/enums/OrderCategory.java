package com.ciamnt.backend.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum OrderCategory {
    CLASSE_IV("Classe IV"),
    CLASSE_V("Classe V"),
    CLASSE_VI("Classe VI"),
    LANTERNAGEM("LANTERNAGEM");

    private final String value;

    OrderCategory(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static OrderCategory fromValue(String value) {
        for (OrderCategory cat : values()) {
            if (cat.value.equalsIgnoreCase(value)) {
                return cat;
            }
        }
        return null;
    }
}
