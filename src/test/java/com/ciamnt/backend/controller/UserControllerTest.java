package com.ciamnt.backend.controller;

import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.model.enums.Role;
import com.ciamnt.backend.service.UserService;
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
public class UserControllerTest {

    private MockMvc mockMvc;

    @Mock
    private UserService userService;

    @InjectMocks
    private UserController userController;

    private ObjectMapper objectMapper = new ObjectMapper();

    private User user;
    private Section section;

    @BeforeEach
    void setUp() {
        // Configuração manual do MockMvc para garantir funcionamento no VS Code
        mockMvc = MockMvcBuilders.standaloneSetup(userController).build();

        section = new Section();
        section.setId(1L);
        section.setName("TI");

        user = new User();
        user.setId(10L);
        user.setName("CARLOS SILVA");
        user.setPassword("hashed_password");
        user.setSection(section);
        user.setRole(Role.ADMIN); // Supondo que Role.ADMIN tenha ID 1 ou similar no mapeamento
    }

    @Nested
    @DisplayName("Testes de Consulta (GET)")
    class GetTests {

        @Test
        @DisplayName("Deve retornar todos os usuários convertidos para UserDTO")
        void shouldReturnAllUsers() throws Exception {
            when(userService.findAll()).thenReturn(List.of(user));

            mockMvc.perform(get("/api/users"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$[0].id").value(10L))
                    .andExpect(jsonPath("$[0].name").value("CARLOS SILVA"))
                    .andExpect(jsonPath("$[0].section_id").value(1L));

            verify(userService, times(1)).findAll();
        }

        @Test
        @DisplayName("Deve retornar usuário por ID")
        void shouldReturnUserById() throws Exception {
            when(userService.findById(10L)).thenReturn(user);

            mockMvc.perform(get("/api/users/10"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("CARLOS SILVA"));
        }
    }

    @Nested
    @DisplayName("Testes de Cadastro (POST)")
    class PostTests {

        @Test
        @DisplayName("Deve criar um usuário com sucesso via payload Map")
        void shouldCreateUser() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("name", "CARLOS SILVA");
            payload.put("password", "123456");
            payload.put("section_id", 1L);
            payload.put("level_id", 1L);

            // Mockando a criação (User, sectionId, levelId)
            when(userService.create(any(User.class), eq(1L), eq(1L))).thenReturn(user);

            mockMvc.perform(post("/api/users")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(10L))
                    .andExpect(jsonPath("$.section_id").value(1L));

            verify(userService, times(1)).create(any(User.class), eq(1L), eq(1L));
        }
    }

    @Nested
    @DisplayName("Testes de Atualização (PATCH)")
    class PatchTests {

        @Test
        @DisplayName("Deve atualizar usuário com sucesso")
        void shouldUpdateUser() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("name", "CARLOS ALTERADO");
            payload.put("section_id", 1L);
            payload.put("level_id", 1L);

            user.setName("CARLOS ALTERADO");

            when(userService.update(eq(10L), any(User.class), eq(1L), eq(1L))).thenReturn(user);

            mockMvc.perform(patch("/api/users/10")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.name").value("CARLOS ALTERADO"));

            verify(userService, times(1)).update(eq(10L), any(User.class), eq(1L), eq(1L));
        }
    }

    @Nested
    @DisplayName("Testes de Exclusão (DELETE)")
    class DeleteTests {

        @Test
        @DisplayName("Deve deletar usuário e retornar 204 No Content")
        void shouldDeleteUser() throws Exception {
            doNothing().when(userService).delete(10L);

            mockMvc.perform(delete("/api/users/10"))
                    .andExpect(status().isNoContent());

            verify(userService, times(1)).delete(10L);
        }
    }
}
