package com.ciamnt.backend.controller;

import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.service.TechnicianService;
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

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class TechnicianControllerTest {

    private MockMvc mockMvc;

    @Mock
    private TechnicianService technicianService;

    @InjectMocks
    private TechnicianController technicianController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private Technician technician;
    private Section section;

    @BeforeEach
    void setUp() {
        // Configuração manual do MockMvc para evitar erros de injeção/contexto
        mockMvc = MockMvcBuilders.standaloneSetup(technicianController).build();

        section = new Section();
        section.setId(1L);
        section.setName("MANUTENÇÃO");

        technician = new Technician();
        technician.setId(5L);
        technician.setName("SGT KEVYN");
        technician.setSection(section);
    }

    @Nested
    @DisplayName("Testes de Consulta (GET)")
    class GetTests {

        @Test
        @DisplayName("Deve retornar todos os técnicos convertidos para DTO")
        void shouldReturnAllTechnicians() throws Exception {
            when(technicianService.findAll()).thenReturn(List.of(technician));

            mockMvc.perform(get("/api/technicians"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(5L))
                    .andExpect(jsonPath("$[0].name").value("SGT KEVYN"))
                    .andExpect(jsonPath("$[0].section_id").value(1L));

            verify(technicianService, times(1)).findAll();
        }

        @Test
        @DisplayName("Deve retornar técnico por ID")
        void shouldReturnById() throws Exception {
            when(technicianService.findById(5L)).thenReturn(technician);

            mockMvc.perform(get("/api/technicians/5"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("SGT KEVYN"));
        }
    }

    @Nested
    @DisplayName("Testes de Cadastro (POST)")
    class PostTests {

        @Test
        @DisplayName("Deve criar técnico com sucesso")
        void shouldCreateTechnician() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("name", "SGT KEVYN");
            payload.put("section_id", 1L);

            when(technicianService.create(any(Technician.class), eq(1L))).thenReturn(technician);

            mockMvc.perform(post("/api/technicians")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(5L))
                    .andExpect(jsonPath("$.section_id").value(1L));
        }
    }

    @Nested
    @DisplayName("Testes de Atualização (PATCH)")
    class PatchTests {

        @Test
        @DisplayName("Deve atualizar técnico com sucesso")
        void shouldUpdateTechnician() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("name", "SGT KEVYN ALTERADO");
            payload.put("section_id", 1L);

            technician.setName("SGT KEVYN ALTERADO");

            when(technicianService.update(eq(5L), any(Technician.class), eq(1L))).thenReturn(technician);

            mockMvc.perform(patch("/api/technicians/5")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("SGT KEVYN ALTERADO"));
        }
    }

    @Nested
    @DisplayName("Testes de Exclusão (DELETE)")
    class DeleteTests {

        @Test
        @DisplayName("Deve deletar técnico e retornar 204 No Content")
        void shouldDeleteTechnician() throws Exception {
            doNothing().when(technicianService).delete(5L);

            mockMvc.perform(delete("/api/technicians/5"))
                    .andExpect(status().isNoContent());

            verify(technicianService, times(1)).delete(5L);
        }
    }
}
