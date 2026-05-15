package com.ciamnt.backend.dto;

import com.ciamnt.backend.model.Section;
import com.ciamnt.backend.model.Order;
import com.ciamnt.backend.model.enums.OrderStatus;
import java.util.List;

public record SectionDTO(
    Long id,
    String name,
    String chief,
    String status,
    long openingOrders,
    long closingOrders
) {
    public SectionDTO(Section section, List<Order> allOrders) {
        this(
            section.getId(),
            section.getName(),
            section.getChief(),
            section.getStatus() != null ? section.getStatus().name() : "INACTIVE",
            // Filtra e conta as ordens OPEN desta seção
            allOrders.stream()
                .filter(o -> o.getSection() != null && o.getSection().getId().equals(section.getId()) && o.getStatus() == OrderStatus.OPEN)
                .count(),
            // Filtra e conta as ordens CLOSE desta seção
            allOrders.stream()
                .filter(o -> o.getSection() != null && o.getSection().getId().equals(section.getId()) && o.getStatus() == OrderStatus.CLOSE)
                .count()
        );
    }
}
