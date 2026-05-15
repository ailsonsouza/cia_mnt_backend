package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Order;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.model.enums.DestinyOM;
import com.ciamnt.backend.model.enums.OrderCategory;
import com.ciamnt.backend.model.enums.OrderStatus;
import com.ciamnt.backend.repository.OrderRepository;
import com.ciamnt.backend.repository.TechnicianRepository;
import com.ciamnt.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private SectionService sectionService;

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private OrderService orderService;

    private Section section;
    private User user;
    private Technician technician;
    private Order order;

    @BeforeEach
    void setUp() {
        section = new Section();
        section.setId(1L);
        section.setName("LANTERNAGEM");

        user = new User();
        user.setId(10L);
        user.setName("ADMIN");

        technician = new Technician();
        technician.setId(5L);
        technician.setName("SGT KEVYN");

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
    @DisplayName("Cenários de Consulta")
    class QueryTests {

        @Test
        @DisplayName("Deve retornar todas as ordens com sucesso")
        void shouldReturnAllOrders() {
            when(orderRepository.findAll()).thenReturn(List.of(order));
            List<Order> result = orderService.findAll();
            assertFalse(result.isEmpty());
            assertEquals(1, result.size());
        }

        @Test
        @DisplayName("Deve encontrar uma ordem por ID")
        void shouldReturnOrderById() {
            when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
            Order result = orderService.findById(100L);
            assertNotNull(result);
            assertEquals(100L, result.getId());
        }

        @Test
        @DisplayName("Deve lançar BusinessException quando ID não existir")
        void shouldThrowExceptionWhenNotFound() {
            when(orderRepository.findById(999L)).thenReturn(Optional.empty());
            assertThrows(BusinessException.class, () -> orderService.findById(999L));
        }
    }

    @Nested
    @DisplayName("Cenários de Criação")
    class CreateTests {

        @Test
        @DisplayName("Deve criar ordem com sucesso (Fluxo Positivo)")
        void shouldCreateOrderSuccessfully() {
            Map<String, Object> payload = createValidPayload();

            when(sectionService.findById(1L)).thenReturn(section);
            when(userRepository.findById(10L)).thenReturn(Optional.of(user));
            when(technicianRepository.findById(5L)).thenReturn(Optional.of(technician));
            when(orderRepository.count()).thenReturn(0L);
            when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

            Order saved = orderService.create(payload);

            assertNotNull(saved);
            assertEquals("ORDEM DE SERVIÇO Nº 1", saved.getOrderNumber());
            assertEquals("FUSCA", saved.getItem()); // Teste do UpperCase
            assertEquals(OrderStatus.OPEN, saved.getStatus());
            verify(orderRepository, times(1)).save(any(Order.class));
        }

        @Test
        @DisplayName("Deve lançar erro quando autor (user_id) é nulo")
        void shouldFailWhenUserIdIsNull() {
            Map<String, Object> payload = new HashMap<>();
            payload.put("section", "1");

            BusinessException ex = assertThrows(BusinessException.class, () -> orderService.create(payload));
            assertEquals("É obrigatório informar o autor (user_id) da Ordem de Serviço.", ex.getMessage());
        }

        @Test
        @DisplayName("Deve lançar erro quando usuário autor não é encontrado no banco")
        void shouldFailWhenUserNotFound() {
            Map<String, Object> payload = createValidPayload();
            when(sectionService.findById(1L)).thenReturn(section);
            when(userRepository.findById(10L)).thenReturn(Optional.empty());

            assertThrows(BusinessException.class, () -> orderService.create(payload));
        }
    }

    @Nested
    @DisplayName("Cenários de Atualização")
    class UpdateTests {

        @Test
        @DisplayName("Deve atualizar campos básicos e formatar strings")
        void shouldUpdateFieldsSuccessfully() {
            Map<String, Object> payload = new HashMap<>();
            payload.put("item", "novo item vtr");
            payload.put("status", "CLOSE");
            payload.put("closingDate", "2026-12-31");

            when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

            Order updated = orderService.update(100L, payload);

            assertEquals("NOVO ITEM VTR", updated.getItem());
            assertEquals(OrderStatus.CLOSE, updated.getStatus());
            assertEquals(LocalDate.parse("2026-12-31"), updated.getClosingDate());
        }

        @Test
        @DisplayName("Deve limpar data de fechamento se vier campo nulo no payload")
        void shouldClearClosingDate() {
            order.setClosingDate(LocalDate.now());
            Map<String, Object> payload = new HashMap<>();
            payload.put("closingDate", null);

            when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
            when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

            Order result = orderService.update(100L, payload);
            assertNull(result.getClosingDate());
        }

        @Test
        @DisplayName("Deve atualizar técnico executor")
        void shouldUpdateTechnician() {
            Map<String, Object> payload = new HashMap<>();
            payload.put("technician", "5");

            when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
            when(technicianRepository.findById(5L)).thenReturn(Optional.of(technician));
            when(orderRepository.save(any(Order.class))).thenAnswer(i -> i.getArgument(0));

            Order result = orderService.update(100L, payload);
            assertEquals(technician, result.getTechnician());
        }
    }

    @Nested
    @DisplayName("Cenários de Remoção")
    class DeleteTests {

        @Test
        @DisplayName("Deve deletar ordem com sucesso")
        void shouldDeleteSuccessfully() {
            when(orderRepository.findById(100L)).thenReturn(Optional.of(order));
            doNothing().when(orderRepository).delete(order);

            assertDoesNotThrow(() -> orderService.delete(100L));
            verify(orderRepository, times(1)).delete(order);
        }
    }

    private Map<String, Object> createValidPayload() {
        Map<String, Object> payload = new HashMap<>();
        payload.put("user_id", "10");
        payload.put("section", "1");
        payload.put("technician", "5");
        payload.put("openDate", "2026-05-12");
        payload.put("category_id", "Classe V");
        payload.put("item", " fusca ");
        payload.put("serialNumber", "abc1234");
        payload.put("partsValue", "500.00");
        payload.put("serviceValue", "100.00");
        payload.put("destiny", "63º BI");
        payload.put("status", "OPEN");
        return payload;
    }
}
