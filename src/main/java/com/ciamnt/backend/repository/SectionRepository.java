package com.ciamnt.backend.repository;

import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.enums.SectionStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SectionRepository extends JpaRepository<Section, Long> {
    
    // Busca todas as seções por um status específico (ex: ACTIVE)
    List<Section> findByStatus(SectionStatus status);

    // Busca seções pelo nome ignorando maiúsculas/minúsculas (útil para filtros)
    List<Section> findByNameContainingIgnoreCase(String name);

    boolean existsByName(String name);

    boolean existsByNameIgnoreCase(String name);
}