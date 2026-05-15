package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.enums.Role;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.repository.UserRepository;
import com.ciamnt.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    public List<User> findAll() {
        return userRepository.findAll();
    }

    public User findById(Long id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado com ID: " + id));
    }

    @Transactional
    public User create(User user, Long sectionId, Long levelId) {
        if (sectionId == null || levelId == null) {
            throw new BusinessException("Seção e Nível de acesso são obrigatórios.");
        }

        Section section = sectionService.findById(sectionId);
        Role role = Role.fromId(levelId);

        user.setName(user.getName().toUpperCase().trim());
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        user.setSection(section);
        user.setRole(role);

        return userRepository.save(user);
    }

    @Transactional
    public User update(Long id, User details, Long sectionId, Long levelId) {
        User existing = findById(id);
        Section section = sectionService.findById(sectionId);
        
        Role role = Role.fromId(levelId);

        existing.setName(details.getName().toUpperCase().trim());
        existing.setSection(section);
        existing.setRole(role);

        if (details.getPassword() != null && !details.getPassword().isBlank()) {
            existing.setPassword(passwordEncoder.encode(details.getPassword()));
        }

        return userRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        User user = findById(id);

        // REGRA DE NEGÓCIO COMPLETA E ATIVADA: Bloqueio de exclusão por Ordem de Serviço vinculada
        boolean hasOrders = orderRepository.existsByUserId(id);

        if (hasOrders) {
            throw new BusinessException("Não é permitido excluir um usuário que possui ordens de serviço vinculadas.");
        }

        userRepository.delete(user);
    }
}
