package com.PetConnect.entities;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;

@Entity
@Table(name = "TB_AVALIACAO", uniqueConstraints = {
        @UniqueConstraint(name = "UK_APPOINTMENT_RATING", columnNames = "APPOINTMENT_ID")
})
@Getter
@Setter
@NoArgsConstructor
public class Rating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "APPOINTMENT_ID", nullable = false, unique = true)
    private Appointment appointment;

    @ManyToOne(optional = false)
    @JoinColumn(name = "PET_OWNER_ID", nullable = false)
    private PetOwner petOwner;

    @ManyToOne(optional = false)
    @JoinColumn(name = "PET_SITTER_ID", nullable = false)
    private PetSitter petSitter;

    @Column(name = "NOTA", nullable = false)
    private Integer grade;

    @Column(name = "COMENTARIO", length = 500)
    private String comment;

    @Column(name = "CREATED_AT", nullable = false)
    private LocalDateTime createdAt;

    @PrePersist
    public void prePersist() {
        if (createdAt == null) {
            createdAt = LocalDateTime.now();
        }
    }
}
