package com.ciamnt.backend.controller;

import com.ciamnt.backend.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;
import static org.hamcrest.Matchers.hasSize;

@ExtendWith(MockitoExtension.class)
public class RoleControllerTest {

    private MockMvc mockMvc;

    @InjectMocks
    private RoleController roleController;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(roleController).build();
    }

    @Test
    @DisplayName("Deve retornar a lista de todos os níveis de acesso (Roles) disponíveis")
    void shouldReturnAllRoles() throws Exception {
        // O número esperado deve ser igual à quantidade de itens no seu Enum Role (ADMIN, CHIEF, USER)
        int expectedSize = Role.values().length;

        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(expectedSize)))
                // Valida o primeiro item (geralmente ADMIN se for a ordem do Enum)
                .andExpect(jsonPath("$[0].name").exists())
                .andExpect(jsonPath("$[0].description").exists());
    }

    @Test
    @DisplayName("Deve conter as roles básicas obrigatórias no retorno")
    void shouldContainBasicRoles() throws Exception {
        mockMvc.perform(get("/api/roles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.name == 'ADMIN')]").exists())
                .andExpect(jsonPath("$[?(@.name == 'USER')]").exists());
    }
}
