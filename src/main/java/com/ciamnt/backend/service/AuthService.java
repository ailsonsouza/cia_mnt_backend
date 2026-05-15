package com.ciamnt.backend.service;

import com.ciamnt.backend.dto.AuthRequestDTO;
import com.ciamnt.backend.dto.AuthResponseDTO;
import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
public class AuthService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public AuthResponseDTO authenticate(AuthRequestDTO request) {
        if (request.login() == null || request.password() == null) {
            throw new BusinessException("Login e senha são obrigatórios.");
        }

        User user = userRepository.findByName(request.login().toUpperCase().trim())
                .orElseThrow(() -> new BusinessException("Usuário não encontrado!"));

        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new BusinessException("Senha incorreta!");
        }

        return new AuthResponseDTO(
            user.getId(),
            user.getName(),
            user.getSection() != null ? user.getSection().getId() : null,
            user.getRole() != null ? user.getRole().name() : "USER"
        );
    }
}
