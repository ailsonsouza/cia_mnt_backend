package com.ciamnt.backend.service;

import com.ciamnt.backend.exception.BusinessException;
import com.ciamnt.backend.model.Order;
import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Technician;
import com.ciamnt.backend.model.User;
import com.ciamnt.backend.model.enums.DestinyOM;
import com.ciamnt.backend.model.enums.OrderCategory;
import com.ciamnt.backend.model.enums.OrderStatus;
import com.ciamnt.backend.repository.OrderRepository;
import com.ciamnt.backend.repository.TechnicianRepository;
import com.ciamnt.backend.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Service
public class OrderService {

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private SectionService sectionService;

    @Autowired
    private TechnicianRepository technicianRepository;

    @Autowired
    private UserRepository userRepository;

    public List<Order> findAll() {
        return orderRepository.findAll();
    }

    public Order findById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Ordem de serviço não encontrada com ID: " + id));
    }

    @Transactional
    public Order create(Map<String, Object> payload) {
        if (payload.get("user_id") == null) {
            throw new BusinessException("É obrigatório informar o autor (user_id) da Ordem de Serviço.");
        }

        Section section = sectionService.findById(Long.valueOf(payload.get("section").toString()));
        User user = userRepository.findById(Long.valueOf(payload.get("user_id").toString()))
                .orElseThrow(() -> new BusinessException("Usuário autor não encontrado."));
        
        Technician technician = null;
        if (payload.get("technician") != null && !payload.get("technician").toString().isBlank()) {
            technician = technicianRepository.findById(Long.valueOf(payload.get("technician").toString())).orElse(null);
        }

        long nextNumber = orderRepository.count() + 1;

        Order order = Order.builder()
                .orderNumber("ORDEM DE SERVIÇO Nº " + nextNumber)
                .openDate(LocalDate.parse(payload.get("openDate").toString()))
                .closingDate(payload.get("closingDate") != null && !payload.get("closingDate").toString().isBlank() ? LocalDate.parse(payload.get("closingDate").toString()) : null)
                .category(OrderCategory.fromValue(payload.get("category_id").toString()))
                .item(payload.get("item").toString().toUpperCase().trim())
                .serialNumber(payload.get("serialNumber").toString().toUpperCase().trim())
                .partsValue(new java.math.BigDecimal(payload.get("partsValue").toString()))
                .serviceValue(new java.math.BigDecimal(payload.get("serviceValue").toString()))
                .destiny(DestinyOM.fromValue(payload.get("destiny").toString()))
                .manutention(payload.get("manutention") != null ? payload.get("manutention").toString() : "")
                .observations(payload.get("observations") != null ? payload.get("observations").toString() : "")
                .status(OrderStatus.valueOf(payload.get("status").toString()))
                .section(section)
                .technician(technician)
                .user(user)
                .build();

        return orderRepository.save(order);
    }

    @Transactional
    public Order update(Long id, Map<String, Object> payload) {
        Order existing = findById(id);

        if (payload.containsKey("openDate")) existing.setOpenDate(LocalDate.parse(payload.get("openDate").toString()));
        if (payload.containsKey("closingDate") && payload.get("closingDate") != null && !payload.get("closingDate").toString().isBlank()) {
            existing.setClosingDate(LocalDate.parse(payload.get("closingDate").toString()));
        } else if (payload.containsKey("closingDate")) {
            existing.setClosingDate(null);
        }
        if (payload.containsKey("category_id")) existing.setCategory(OrderCategory.fromValue(payload.get("category_id").toString()));
        if (payload.containsKey("item")) existing.setItem(payload.get("item").toString().toUpperCase().trim());
        if (payload.containsKey("serialNumber")) existing.setSerialNumber(payload.get("serialNumber").toString().toUpperCase().trim());
        if (payload.containsKey("partsValue")) existing.setPartsValue(new java.math.BigDecimal(payload.get("partsValue").toString()));
        if (payload.containsKey("serviceValue")) existing.setServiceValue(new java.math.BigDecimal(payload.get("serviceValue").toString()));
        if (payload.containsKey("destiny")) existing.setDestiny(DestinyOM.fromValue(payload.get("destiny").toString()));
        if (payload.containsKey("manutention")) existing.setManutention(payload.get("manutention").toString());
        if (payload.containsKey("observations")) existing.setObservations(payload.get("observations").toString());
        if (payload.containsKey("status")) existing.setStatus(OrderStatus.valueOf(payload.get("status").toString()));

        if (payload.containsKey("technician") && payload.get("technician") != null && !payload.get("technician").toString().isBlank()) {
            Technician tech = technicianRepository.findById(Long.valueOf(payload.get("technician").toString())).orElse(null);
            existing.setTechnician(tech);
        }

        return orderRepository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        Order order = findById(id);
        orderRepository.delete(order);
    }
}
