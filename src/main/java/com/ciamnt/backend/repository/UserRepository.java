package com.ciamnt.backend.repository;

import com.ciamnt.backend.model.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface UserRepository extends JpaRepository<User, Long> {
    // Método essencial para autenticação futura
    Optional<User> findByName(String name);
}
