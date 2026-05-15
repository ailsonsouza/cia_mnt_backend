package com.ciamnt.backend.controller;

import com.ciamnt.backend.dto.AuthRequestDTO;
import com.ciamnt.backend.dto.AuthResponseDTO;
import com.ciamnt.backend.service.AuthService;
import com.ciamnt.backend.exception.BusinessException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class AuthControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AuthService authService;

    @InjectMocks
    private AuthController authController;

    private ObjectMapper objectMapper = new ObjectMapper();

    @BeforeEach
    void setUp() {
        // Configuração standalone simples
        mockMvc = MockMvcBuilders.standaloneSetup(authController).build();
    }

    @Test
    @DisplayName("Deve realizar login com sucesso e retornar AuthResponseDTO")
    void shouldLoginSuccessfully() throws Exception {
        AuthRequestDTO request = new AuthRequestDTO("ADMIN", "admin123");
        AuthResponseDTO response = new AuthResponseDTO(1L, "ADMIN", 10L, "ADMIN");

        when(authService.authenticate(any(AuthRequestDTO.class))).thenReturn(response);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("ADMIN"))
                .andExpect(jsonPath("$.roleName").value("ADMIN"));
    }

    @Test
    @DisplayName("Deve validar que a exceção BusinessException é lançada quando a autenticação falha")
    void shouldThrowBusinessExceptionWhenAuthenticationFails() {
        AuthRequestDTO request = new AuthRequestDTO("INVALIDO", "senha");

        // Configura o mock para lançar a exceção
        when(authService.authenticate(any(AuthRequestDTO.class)))
                .thenThrow(new BusinessException("Usuário não encontrado ou senha incorreta!"));

        // Como o MockMvc standalone não captura a exceção sem um Advice configurado,
        // a forma correta de testar isso é validar que a chamada perform() lança a causa original.
        assertThatThrownBy(() -> 
            mockMvc.perform(post("/api/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .content(objectMapper.writeValueAsString(request)))
        ).hasCauseInstanceOf(BusinessException.class)
         .hasMessageContaining("Usuário não encontrado ou senha incorreta!");
    }
}
