package com.ciamnt.backend.model;

import com.ciamnt.backend.model.enums.SectionStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.*;

@Entity
@Table(name = "sections")
@Getter 
@Setter
@NoArgsConstructor 
@AllArgsConstructor 
@Builder
public class Section {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    @NotBlank(message = "O nome da seção não pode estar em branco")
    @Size(min = 3, max = 50, message = "O nome deve ter entre 3 e 50 caracteres")
    private String name;

    @Column(nullable = true)
    private String chief;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private SectionStatus status = SectionStatus.ACTIVE;

    @Builder.Default
    private Integer openingOrders = 0;

    @Builder.Default
    private Integer closingOrders = 0;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Section other)) return false;
        return id != null && id.equals(other.getId());
    }

    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}