package com.ciamnt.backend.controller;

import com.ciamnt.backend.model.Order;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.model.enums.DestinyOM;
import com.ciamnt.backend.model.enums.OrderCategory;
import com.ciamnt.backend.model.enums.OrderStatus;
import com.ciamnt.backend.service.OrderService;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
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

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.Map;

import static org.mockito.ArgumentMatchers.anyMap;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
public class OrderControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OrderService orderService;

    @InjectMocks
    private OrderController orderController;

    private ObjectMapper objectMapper;

    private Order order;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(orderController).build();
        
        objectMapper = new ObjectMapper();
        objectMapper.registerModule(new JavaTimeModule());

        Section section = new Section();
        section.setId(1L);

        User user = new User();
        user.setId(10L);

        order = Order.builder()
                .id(100L)
                .orderNumber("ORDEM DE SERVIÇO Nº 1")
                .item("VIATURA VTR")
                .serialNumber("EB12345")
                .partsValue(new BigDecimal("100.00"))
                .serviceValue(new BigDecimal("200.00"))
                .openDate(LocalDate.now())
                .status(OrderStatus.OPEN)
                .category(OrderCategory.CLASSE_V)
                .destiny(DestinyOM.BI_63)
                .section(section)
                .user(user)
                .build();
    }

    @Nested
    @DisplayName("Testes de Consulta (GET)")
    class GetTests {


        @Test
        @DisplayName("Deve retornar uma ordem específica por ID")
        void shouldReturnOrderById() throws Exception {
            when(orderService.findById(100L)).thenReturn(order);

            // Aqui o retorno NÃO é um array, é um objeto único {}, então $. funciona
            mockMvc.perform(get("/api/orders/100"))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.id").value(100L))
                    .andExpect(jsonPath("$.orderNumber").value("ORDEM DE SERVIÇO Nº 1"));

            verify(orderService, times(1)).findById(100L);
        }
    }

    @Nested
    @DisplayName("Testes de Cadastro (POST)")
    class PostTests {

        @Test
        @DisplayName("Deve criar uma nova ordem com sucesso")
        void shouldCreateOrder() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("item", "VIATURA VTR");
            payload.put("section", 1);
            payload.put("user_id", 10);

            when(orderService.create(anyMap())).thenReturn(order);

            mockMvc.perform(post("/api/orders")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isCreated())
                    .andExpect(jsonPath("$.id").value(100L));

            verify(orderService, times(1)).create(anyMap());
        }
    }

    @Nested
    @DisplayName("Testes de Atualização (PATCH)")
    class PatchTests {

        @Test
        @DisplayName("Deve atualizar uma ordem com sucesso")
        void shouldUpdateOrder() throws Exception {
            Map<String, Object> payload = new HashMap<>();
            payload.put("status", "CLOSE");

            order.setStatus(OrderStatus.CLOSE);
            when(orderService.update(eq(100L), anyMap())).thenReturn(order);

            mockMvc.perform(patch("/api/orders/100")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(payload)))
                    .andExpect(status().isOk())
                    .andExpect(jsonPath("$.status").value("CLOSE"));

            verify(orderService, times(1)).update(eq(100L), anyMap());
        }
    }

    @Nested
    @DisplayName("Testes de Exclusão (DELETE)")
    class DeleteTests {

        @Test
        @DisplayName("Deve deletar uma ordem e retornar 204 No Content")
        void shouldDeleteOrder() throws Exception {
            doNothing().when(orderService).delete(100L);

            mockMvc.perform(delete("/api/orders/100"))
                    .andExpect(status().isNoContent());

            verify(orderService, times(1)).delete(100L);
        }
    }
}
