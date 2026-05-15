package com.ciamnt.backend.controller;

import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.enums.SectionStatus;
import com.ciamnt.backend.service.SectionService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.util.List;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class SectionControllerTest {

    private MockMvc mockMvc;

    @Mock
    private SectionService sectionService;

    @InjectMocks
    private SectionController sectionController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Section section;

    @BeforeEach
    void setUp() {
        // Configuração manual para garantir funcionamento no VS Code
        mockMvc = MockMvcBuilders.standaloneSetup(sectionController).build();

        section = new Section();
        section.setId(1L);
        section.setName("MANUTENCAO ARMAMENTO");
        section.setStatus(SectionStatus.ACTIVE);
    }

    @Nested
    @DisplayName("Testes de Consulta (GET)")
    class GetTests {

        @Test
        @DisplayName("Deve retornar todas as seções")
        void shouldReturnAllSections() throws Exception {
            when(sectionService.findAll()).thenReturn(List.of(section));

            mockMvc.perform(get("/api/sections"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(1L))
                    .andExpect(jsonPath("$[0].name").value("MANUTENCAO ARMAMENTO"));

            verify(sectionService, times(1)).findAll();
        }

        @Test
        @DisplayName("Deve retornar apenas seções ativas")
        void shouldReturnActiveSections() throws Exception {
            when(sectionService.findActiveSections()).thenReturn(List.of(section));

            mockMvc.perform(get("/api/sections/active"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].status").value("ACTIVE"));

            verify(sectionService, times(1)).findActiveSections();
        }

        @Test
        @DisplayName("Deve retornar seção por ID")
        void shouldReturnSectionById() throws Exception {
            when(sectionService.findById(1L)).thenReturn(section);

            mockMvc.perform(get("/api/sections/1"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("MANUTENCAO ARMAMENTO"));
        }
    }

    @Nested
    @DisplayName("Testes de Cadastro (POST)")
    class PostTests {

        @Test
        @DisplayName("Deve criar uma seção com sucesso")
        void shouldCreateSection() throws Exception {
            when(sectionService.create(any(Section.class))).thenReturn(section);

            mockMvc.perform(post("/api/sections")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(section)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(1L))
                    .andExpect(jsonPath("$.name").value("MANUTENCAO ARMAMENTO"));

            verify(sectionService, times(1)).create(any(Section.class));
        }
    }

    @Nested
    @DisplayName("Testes de Atualização (PATCH)")
    class PatchTests {

        @Test
        @DisplayName("Deve atualizar seção com sucesso")
        void shouldUpdateSection() throws Exception {
            Section details = new Section();
            details.setName("NOME ALTERADO");

            Section updated = new Section();
            updated.setId(1L);
            updated.setName("NOME ALTERADO");

            when(sectionService.update(eq(1L), any(Section.class))).thenReturn(updated);

            mockMvc.perform(patch("/api/sections/1")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(details)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("NOME ALTERADO"));

            verify(sectionService, times(1)).update(eq(1L), any(Section.class));
        }
    }

    @Nested
    @DisplayName("Testes de Exclusão (DELETE)")
    class DeleteTests {

        @Test
        @DisplayName("Deve deletar seção e retornar 204 No Content")
        void shouldDeleteSection() throws Exception {
            doNothing().when(sectionService).delete(1L);

            mockMvc.perform(delete("/api/sections/1"))
                    .andExpect(status().isNoContent());

            verify(sectionService, times(1)).delete(1L);
        }
    }
}
