package com.ciamnt.backend.model;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "technicians")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Technician {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    // Relacionamento: Muitos técnicos pertencem a uma Seção
    @ManyToOne
    @JoinColumn(name = "section_id", nullable = false)
    private Section section;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Technician other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}