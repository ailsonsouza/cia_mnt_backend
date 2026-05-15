package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.enums.SectionStatus;
import com.ciamnt.backend.repository.SectionRepository;
import com.ciamnt.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SectionService {

    @Autowired
    private SectionRepository sectionRepository;

    @Autowired
    private OrderRepository orderRepository;

    public List<Section> findAll() {
        return sectionRepository.findAll();
    }

    public List<Section> findActiveSections() {
        return sectionRepository.findByStatus(SectionStatus.ACTIVE);
    }

    public Section findById(Long id) {
        return sectionRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Seção não encontrada com ID: " + id));
    }

    @Transactional
    public Section create(Section section) {
        String normalizedName = section.getName().toUpperCase().trim();
        
        // REGRA DE NEGÓCIO: Não permitir nomes duplicados
        if (sectionRepository.existsByName(normalizedName)) {
            throw new BusinessException("Já existe uma seção cadastrada com o nome: " + normalizedName);
        }

        section.setName(normalizedName);
        section.setStatus(SectionStatus.ACTIVE); // Força status ativo na criação
        
        return sectionRepository.save(section);
    }

    @Transactional
    public Section update(Long id, Section details) {
        Section existingSection = findById(id);
        
        existingSection.setName(details.getName().toUpperCase().trim());
        existingSection.setChief(details.getChief());
        
        if (details.getStatus() != null) {
            existingSection.setStatus(details.getStatus());
        }

        return sectionRepository.save(existingSection);
    }

    @Transactional
    public void delete(Long id) {
        Section section = findById(id);

        // REGRA DE NEGÓCIO ATIVADA: Bloqueio de exclusão por OS vinculada
        boolean hasOrders = orderRepository.existsBySectionId(id);
        if (hasOrders) { 
            throw new BusinessException("Não é permitido excluir uma seção que possui ordens de serviço vinculadas.");
        }

        sectionRepository.delete(section);
    }
}
