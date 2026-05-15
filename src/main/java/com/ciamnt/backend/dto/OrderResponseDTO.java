package com.ciamnt.backend.dto;

import com.ciamnt.backend.model.Order;
import java.math.BigDecimal;
import java.time.LocalDate;

public record OrderResponseDTO(
    Long id,
    String orderNumber,
    LocalDate openDate,
    LocalDate closingDate,
    String category_id,
    String item,
    String serialNumber,
    BigDecimal partsValue,
    BigDecimal serviceValue,
    String destiny,
    Long section,
    Long technician,
    Long user_id, // Campo adicionado
    String manutention,
    String observations,
    String status
) {
    public OrderResponseDTO(Order order) {
        this(
            order.getId(),
            order.getOrderNumber(),
            order.getOpenDate(),
            order.getClosingDate(),
            order.getCategory() != null ? order.getCategory().getValue() : null,
            order.getItem(),
            order.getSerialNumber(),
            order.getPartsValue(),
            order.getServiceValue(),
            order.getDestiny() != null ? order.getDestiny().getValue() : null,
            order.getSection() != null ? order.getSection().getId() : null,
            order.getTechnician() != null ? order.getTechnician().getId() : null,
            order.getUser() != null ? order.getUser().getId() : null,
            order.getManutention(),
            order.getObservations(),
            order.getStatus() != null ? order.getStatus().name() : null
        );
    }
}
