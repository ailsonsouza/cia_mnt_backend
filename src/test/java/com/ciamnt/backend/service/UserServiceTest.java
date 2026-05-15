package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.model.enums.Role;
import com.ciamnt.backend.repository.UserRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private SectionService sectionService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserService userService;

    private User user;
    private Section section;

    @BeforeEach
    void setUp() {
        section = new Section();
        section.setId(10L);
        section.setName("TI");

        user = new User();
        user.setId(1L);
        user.setName("  Carlos Silva  ");
        user.setPassword("rawPassword123");
        user.setSection(section);
        user.setRole(Role.USER);
    }

    @Nested
    @DisplayName("Testes do método findAll")
    class FindAllTests {

        @Test
        @DisplayName("Deve retornar uma lista com todos os usuários cadastrados")
        void shouldReturnListOfUsers() {
            when(userRepository.findAll()).thenReturn(List.of(user));

            List<User> result = userService.findAll();

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(userRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Testes do método findById")
    class FindByIdTests {

        @Test
        @DisplayName("Deve retornar o usuário quando o ID informado existir no banco")
        void shouldReturnUserWhenIdExists() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            User result = userService.findById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
            verify(userRepository, times(1)).findById(1L);
        }

        @Test
        @DisplayName("Deve lançar BusinessException quando o ID não for encontrado")
        void shouldThrowExceptionWhenIdDoesNotExist() {
            when(userRepository.findById(99L)).thenReturn(Optional.empty());

            BusinessException exception = assertThrows(BusinessException.class, () -> 
                userService.findById(99L)
            );

            assertEquals("Usuário não encontrado com ID: 99", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Testes do método create")
    class CreateTests {

        @Test
        @DisplayName("Deve cadastrar usuário com sucesso formatando o nome e encriptando a senha")
        void shouldCreateUserSuccessfully() {
            when(sectionService.findById(10L)).thenReturn(section);
            when(passwordEncoder.encode("rawPassword123")).thenReturn("hashedPassword123");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            // ID 3L corresponde ao Role.USER no método Role.fromId(3L)
            User saved = userService.create(user, 10L, 3L);

            assertNotNull(saved);
            assertEquals("CARLOS SILVA", saved.getName()); // Testa toUpperCase().trim()
            assertEquals("hashedPassword123", saved.getPassword()); // Testa hashing da senha
            assertEquals(section, saved.getSection());
            assertEquals(Role.USER, saved.getRole());
            verify(userRepository, times(1)).save(any(User.class));
        }

        @Test
        @DisplayName("Deve lançar BusinessException quando o ID da seção for nulo")
        void shouldThrowExceptionWhenSectionIdIsNull() {
            BusinessException exception = assertThrows(BusinessException.class, () -> 
                userService.create(user, null, 3L)
            );

            assertEquals("Seção e Nível de acesso são obrigatórios.", exception.getMessage());
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar BusinessException quando o ID do nível de acesso for nulo")
        void shouldThrowExceptionWhenLevelIdIsNull() {
            BusinessException exception = assertThrows(BusinessException.class, () -> 
                userService.create(user, 10L, null)
            );

            assertEquals("Seção e Nível de acesso são obrigatórios.", exception.getMessage());
            verify(userRepository, never()).save(any());
        }

        @Test
        @DisplayName("Deve lançar IllegalArgumentException quando o ID do nível for inválido")
        void shouldThrowExceptionWhenLevelIdIsInvalid() {
            when(sectionService.findById(10L)).thenReturn(section);

            assertThrows(IllegalArgumentException.class, () -> 
                userService.create(user, 10L, 99L) // ID inexistente no enum Role
            );
            verify(userRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Testes do método update")
    class UpdateTests {

        @Test
        @DisplayName("Deve atualizar os dados e a senha se um novo password válido for enviado")
        void shouldUpdateUserAndChangePassword() {
            User existingUser = new User(1L, "ANTIGO NOME", "oldHash", section, Role.USER);
            User updatedDetails = new User();
            updatedDetails.setName("  novo nome  ");
            updatedDetails.setPassword("newRawPassword");

            when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
            when(sectionService.findById(10L)).thenReturn(section);
            when(passwordEncoder.encode("newRawPassword")).thenReturn("newHashedPassword");
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            User result = userService.update(1L, updatedDetails, 10L, 1L); // 1L = Role.ADMIN

            assertEquals("NOVO NOME", result.getName());
            assertEquals("newHashedPassword", result.getPassword());
            assertEquals(Role.ADMIN, result.getRole());
            verify(passwordEncoder, times(1)).encode("newRawPassword");
        }

        @Test
        @DisplayName("Deve atualizar os dados mas MANTER a senha antiga se o novo password for nulo ou em branco")
        void shouldUpdateUserAndKeepOldPasswordWhenNewPasswordIsEmpty() {
            User existingUser = new User(1L, "ANTIGO NOME", "oldHash", section, Role.USER);
            User updatedDetails = new User();
            updatedDetails.setName("Novo Nome");
            updatedDetails.setPassword(""); // Em branco

            when(userRepository.findById(1L)).thenReturn(Optional.of(existingUser));
            when(sectionService.findById(10L)).thenReturn(section);
            when(userRepository.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

            User result = userService.update(1L, updatedDetails, 10L, 2L); // 2L = Role.CHIEF

            assertEquals("NOVO NOME", result.getName());
            assertEquals("oldHash", result.getPassword()); // Mantém
            assertEquals(Role.CHIEF, result.getRole());
            verify(passwordEncoder, never()).encode(anyString());
        }
    }

    @Nested
    @DisplayName("Testes do método delete")
    class DeleteTests {

        @Test
        @DisplayName("Deve remover o usuário com sucesso quando não existirem ordens vinculadas")
        void shouldDeleteUserWhenNoOrdersExist() {
            when(userRepository.findById(1L)).thenReturn(Optional.of(user));

            assertDoesNotThrow(() -> userService.delete(1L));

            verify(userRepository, times(1)).delete(user);
        }

        // Nota: O cenário de falha com ordens vinculadas (hasOrders = true) passará a fazer sentido
        // e ser testável assim que injetarmos o repositório de ordens na lógica do service.
    }
}
