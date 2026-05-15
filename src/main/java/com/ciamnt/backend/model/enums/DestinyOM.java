package com.ciamnt.backend.model.enums;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonValue;

public enum DestinyOM {
    CIA_C_14("Cia C 14ª Bda Inf Mtz"),
    BI_63("63º BI"),
    BI_62("62º BI"),
    BI_23("23º BI"),
    GAC_28("28º GAC"),
    B_LOG_27("27º B Log"),
    CIA_E_CMB_14("14ª Cia E Cmb"),
    PEL_PE_14("14º Pel PE");

    private final String value;

    DestinyOM(String value) {
        this.value = value;
    }

    @JsonValue
    public String getValue() {
        return value;
    }

    @JsonCreator
    public static DestinyOM fromValue(String value) {
        for (DestinyOM om : values()) {
            if (om.value.equalsIgnoreCase(value)) {
                return om;
            }
        }
        return null;
    }
}
