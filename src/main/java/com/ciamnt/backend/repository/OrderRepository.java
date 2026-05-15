package com.ciamnt.backend.repository;

import com.ciamnt.backend.model.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface OrderRepository extends JpaRepository<Order, Long> {
    boolean existsByTechnicianId(Long technicianId);
    boolean existsBySectionId(Long sectionId);
    boolean existsByUserId(Long userId); // Adicionado para a trava do UserService
}
