package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.enums.SectionStatus;
import com.ciamnt.backend.repository.SectionRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SectionServiceUnitTest {

    @Mock
    private SectionRepository sectionRepository;

    @InjectMocks
    private SectionService sectionService;

    // --- TESTES DE CRIAÇÃO (CREATE) ---

    @Test
    @DisplayName("Should format name correctly (UpperCase + Trim) and set Active status")
    void shouldCreateSectionSuccessfully() {
        // Arrange
        Section section = Section.builder()
                .name("  eletronica  ")
                .chief("Andre")
                .build();

        // O Service envia "ELETRONICA" para o repositório
        when(sectionRepository.existsByName("ELETRONICA")).thenReturn(false);
        when(sectionRepository.save(any(Section.class))).thenAnswer(i -> i.getArguments()[0]);

        // Act
        Section result = sectionService.create(section);

        // Assert
        assertThat(result.getName()).isEqualTo("ELETRONICA");
        assertThat(result.getStatus()).isEqualTo(SectionStatus.ACTIVE);
        verify(sectionRepository).save(any(Section.class));
    }

    @Test
    @DisplayName("Should create section even if chief is null")
    void shouldCreateSectionWithoutChief() {
        Section section = Section.builder().name("Logística").chief(null).build();
        
        when(sectionRepository.existsByName("LOGÍSTICA")).thenReturn(false);
        when(sectionRepository.save(any(Section.class))).thenAnswer(i -> i.getArguments()[0]);

        Section result = sectionService.create(section);

        assertThat(result.getChief()).isNull();
        assertThat(result.getName()).isEqualTo("LOGÍSTICA");
    }

    @Test
    @DisplayName("Should throw BusinessException for duplicate names")
    void shouldFailForDuplicateName() {
        Section section = Section.builder().name("Mecânica").build();
        // O Service normaliza para "MECÂNICA" antes de checar
        when(sectionRepository.existsByName("MECÂNICA")).thenReturn(true);

        BusinessException exception = assertThrows(BusinessException.class, () -> 
            sectionService.create(section)
        );
        
        assertThat(exception.getMessage()).contains("Já existe uma seção cadastrada");
        verify(sectionRepository, never()).save(any());
    }

    // --- TESTES DE BUSCA (READ) ---

    @Test
    @DisplayName("Should return all active sections")
    void shouldFindActiveSections() {
        List<Section> actives = List.of(new Section(), new Section());
        when(sectionRepository.findByStatus(SectionStatus.ACTIVE)).thenReturn(actives);

        List<Section> result = sectionService.findActiveSections();

        assertThat(result).hasSize(2);
        verify(sectionRepository).findByStatus(SectionStatus.ACTIVE);
    }

    @Test
    @DisplayName("Should throw RuntimeException when ID is not found")
    void shouldFailForInvalidId() {
        when(sectionRepository.findById(99L)).thenReturn(Optional.empty());

        assertThrows(RuntimeException.class, () -> sectionService.findById(99L));
    }

    // --- TESTES DE ATUALIZAÇÃO (UPDATE) ---

    @Test
    @DisplayName("Should update all allowed fields")
    void shouldUpdateSectionSuccessfully() {
        Section existing = Section.builder().id(1L).name("VELHA").chief("Antigo").status(SectionStatus.ACTIVE).build();
        Section updates = Section.builder().name("nova").chief("Novo Chefe").status(SectionStatus.INACTIVE).build();

        when(sectionRepository.findById(1L)).thenReturn(Optional.of(existing));
        when(sectionRepository.save(any(Section.class))).thenAnswer(i -> i.getArguments()[0]);

        Section result = sectionService.update(1L, updates);

        assertThat(result.getName()).isEqualTo("NOVA");
        assertThat(result.getChief()).isEqualTo("Novo Chefe");
        assertThat(result.getStatus()).isEqualTo(SectionStatus.INACTIVE);
    }

    // --- TESTES DE EXCLUSÃO (DELETE) ---

    @Test
    @DisplayName("Should delete section successfully")
    void shouldDeleteSection() {
        Section section = Section.builder().id(1L).name("TESTE").build();
        when(sectionRepository.findById(1L)).thenReturn(Optional.of(section));

        sectionService.delete(1L);

        verify(sectionRepository, times(1)).delete(section);
    }
}