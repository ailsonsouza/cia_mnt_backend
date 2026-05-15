package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.repository.TechnicianRepository;
import com.ciamnt.backend.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TechnicianService {

    @Autowired
    private TechnicianRepository technicianRepository;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private OrderRepository orderRepository;

    public List<Technician> findAll() {
        return technicianRepository.findAll();
    }

    public List<Technician> findBySection(Long sectionId) {
        return technicianRepository.findBySectionId(sectionId);
    }

    public Technician findById(Long id) {
        return technicianRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Técnico não encontrado com ID: " + id));
    }

    @Transactional
    public Technician create(Technician technician, Long sectionId) {
        if (sectionId == null) {
            throw new BusinessException("É obrigatório informar uma seção para o técnico.");
        }

        Section section = sectionService.findById(sectionId);
        
        technician.setName(technician.getName().toUpperCase().trim());
        technician.setSection(section);
        
        return technicianRepository.save(technician);
    }

    @Transactional
    public Technician update(Long id, Technician details, Long sectionId) {
        Technician existing = findById(id);
        Section section = sectionService.findById(sectionId);

        existing.setName(details.getName().toUpperCase().trim());
        existing.setSection(section);

        return technicianRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Technician technician = findById(id);

        // REGRA DE NEGÓCIO ATIVADA: Bloqueio de exclusão por OS vinculada
        boolean hasOrders = orderRepository.existsByTechnicianId(id);
        
        if (hasOrders) {
            throw new BusinessException("Não é permitido excluir um técnico que possui ordens de serviço em seu nome.");
        }

        technicianRepository.delete(technician);
    }
}
