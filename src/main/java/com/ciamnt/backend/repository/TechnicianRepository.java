package com.ciamnt.backend.repository;

import com.ciamnt.backend.model.Technician;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface TechnicianRepository extends JpaRepository<Technician, Long> {
    // Busca técnicos vinculados a uma seção específica
    List<Technician> findBySectionId(Long sectionId);
}