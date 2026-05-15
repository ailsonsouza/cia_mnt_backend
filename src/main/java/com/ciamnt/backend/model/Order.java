package com.ciamnt.backend.model;

import com.ciamnt.backend.model.enums.OrderCategory;
import com.ciamnt.backend.model.enums.DestinyOM;
import com.ciamnt.backend.model.enums.OrderStatus;
import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "orders")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Order {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "order_number", nullable = false, unique = true)
    private String orderNumber;

    @Column(nullable = false)
    private String item;

    @Column(name = "serial_number", nullable = false)
    private String serialNumber;

    @Column(name = "parts_value", nullable = false)
    private BigDecimal partsValue;

    @Column(name = "service_value", nullable = false)
    private BigDecimal serviceValue;

    @Column(name = "open_date", nullable = false)
    private LocalDate openDate;

    @Column(name = "closing_date")
    private LocalDate closingDate;

    @Column(columnDefinition = "TEXT")
    private String manutention;

    @Column(columnDefinition = "TEXT")
    private String observations;

    @ManyToOne
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @ManyToOne
    @JoinColumn(name = "technician_id")
    private Technician technician;

    // Relacionamento adicionado: Rastreia qual usuário criou a Ordem de Serviço
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @Enumerated(EnumType.STRING)
    @Column(name = "category", nullable = false)
    private OrderCategory category;

    @Enumerated(EnumType.STRING)
    @Column(name = "destiny", nullable = false)
    private DestinyOM destiny;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false)
    private OrderStatus status;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Order other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
