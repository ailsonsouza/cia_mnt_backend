package com.ciamnt.backend.model.enums;

import lombok.Getter;

@Getter
public enum Role {
    ADMIN(1L, "Administrador"),
    CHIEF(2L, "Chefe de Seção"),
    USER(3L, "Usuário Comum");

    private final Long id;
    private final String description;

    Role(Long id, String description) {
        this.id = id;
        this.description = description;
    }

    public static Role fromId(Long id) {
        if (id == null) return null;
        for (Role role : values()) {
            if (role.getId().equals(id)) {
                return role;
            }
        }
        throw new IllegalArgumentException("Nível de acesso inválido para o ID: " + id);
    }
}
