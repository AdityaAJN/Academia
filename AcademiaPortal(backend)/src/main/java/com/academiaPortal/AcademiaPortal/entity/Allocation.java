
package com.academiaPortal.AcademiaPortal.entity;

import java.time.LocalDateTime;

import com.academiaPortal.AcademiaPortal.enums.AllocationStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "allocations",
    uniqueConstraints = {
        @UniqueConstraint(columnNames = {"student_id"})
    }
)
@Getter
@Setter
@NoArgsConstructor
public class Allocation {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "student_id", nullable = false)
    private StudentProfile student;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @Enumerated(EnumType.STRING)
    private AllocationStatus allocationStatus;

    private LocalDateTime allocatedAt;

    @PrePersist
    public void onCreate() {
        allocatedAt = LocalDateTime.now();
    }
}
