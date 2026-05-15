package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.repository.TechnicianRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class TechnicianServiceTest {

    @Mock
    private TechnicianRepository technicianRepository;

    @Mock
    private SectionService sectionService;

    @InjectMocks
    private TechnicianService technicianService;

    private Technician technician;
    private Section section;

    @BeforeEach
    void setUp() {
        section = new Section();
        section.setId(1L);

        technician = new Technician();
        technician.setId(1L);
        technician.setName("  João Silva  ");
        technician.setSection(section);
    }

    @Nested
    @DisplayName("Testes do método findAll")
    class FindAllTests {
        @Test
        @DisplayName("Deve retornar uma lista de técnicos")
        void shouldReturnListOfTechnicians() {
            when(technicianRepository.findAll()).thenReturn(List.of(technician));

            List<Technician> result = technicianService.findAll();

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(technicianRepository, times(1)).findAll();
        }
    }

    @Nested
    @DisplayName("Testes do método findBySection")
    class FindBySectionTests {
        @Test
        @DisplayName("Deve retornar técnicos filtrados por seção")
        void shouldReturnTechniciansBySectionId() {
            when(technicianRepository.findBySectionId(1L)).thenReturn(List.of(technician));

            List<Technician> result = technicianService.findBySection(1L);

            assertNotNull(result);
            assertEquals(1, result.size());
            verify(technicianRepository, times(1)).findBySectionId(1L);
        }
    }

    @Nested
    @DisplayName("Testes do método findById")
    class FindByIdTests {
        @Test
        @DisplayName("Deve retornar um técnico quando o ID existir")
        void shouldReturnTechnicianWhenIdExists() {
            when(technicianRepository.findById(1L)).thenReturn(Optional.of(technician));

            Technician result = technicianService.findById(1L);

            assertNotNull(result);
            assertEquals(1L, result.getId());
        }

        @Test
        @DisplayName("Deve lançar BusinessException quando o ID não existir")
        void shouldThrowExceptionWhenIdDoesNotExist() {
            when(technicianRepository.findById(99L)).thenReturn(Optional.empty());

            BusinessException exception = assertThrows(BusinessException.class, () -> 
                technicianService.findById(99L)
            );

            assertEquals("Técnico não encontrado com ID: 99", exception.getMessage());
        }
    }

    @Nested
    @DisplayName("Testes do método create")
    class CreateTests {
        @Test
        @DisplayName("Deve criar técnico com sucesso, formatando o nome em maiúsculas")
        void shouldCreateTechnicianWithFormattedName() {
            when(sectionService.findById(1L)).thenReturn(section);
            when(technicianRepository.save(any(Technician.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Technician saved = technicianService.create(technician, 1L);

            assertNotNull(saved);
            assertEquals("JOÃO SILVA", saved.getName());
            assertEquals(section, saved.getSection());
            verify(technicianRepository, times(1)).save(any(Technician.class));
        }

        @Test
        @DisplayName("Deve lançar exceção quando o ID da seção for nulo")
        void shouldThrowExceptionWhenSectionIdIsNull() {
            BusinessException exception = assertThrows(BusinessException.class, () -> 
                technicianService.create(technician, null)
            );

            assertEquals("É obrigatório informar uma seção para o técnico.", exception.getMessage());
            verify(technicianRepository, never()).save(any());
        }
    }

    @Nested
    @DisplayName("Testes do método update")
    class UpdateTests {
        @Test
        @DisplayName("Deve atualizar técnico com sucesso")
        void shouldUpdateTechnicianSuccessfully() {
            Technician existing = new Technician();
            existing.setId(1L);
            existing.setName("NOME ANTIGO");

            Technician updates = new Technician();
            updates.setName("  novo nome  ");

            when(technicianRepository.findById(1L)).thenReturn(Optional.of(existing));
            when(sectionService.findById(1L)).thenReturn(section);
            when(technicianRepository.save(any(Technician.class))).thenAnswer(invocation -> invocation.getArgument(0));

            Technician updated = technicianService.update(1L, updates, 1L);

            assertNotNull(updated);
            assertEquals("NOVO NOME", updated.getName());
            assertEquals(section, updated.getSection());
        }
    }

    @Nested
    @DisplayName("Testes do método delete")
    class DeleteTests {
        @Test
        @DisplayName("Deve deletar técnico quando não houver ordens de serviço")
        void shouldDeleteTechnicianWhenNoOrdersExist() {
            when(technicianRepository.findById(1L)).thenReturn(Optional.of(technician));

            assertDoesNotThrow(() -> technicianService.delete(1L));

            verify(technicianRepository, times(1)).delete(technician);
        }
    }
}
