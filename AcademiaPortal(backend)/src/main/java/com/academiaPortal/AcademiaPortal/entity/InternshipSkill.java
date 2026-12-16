
package com.academiaPortal.AcademiaPortal.entity;

import com.academiaPortal.AcademiaPortal.enums.ProficiencyLevel;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(
    name = "internship_skills",
    uniqueConstraints = {
        @UniqueConstraint(
            columnNames = {"internship_id", "skill_id"}
        )
    }
)
@Getter
@Setter
@NoArgsConstructor
public class InternshipSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "internship_id", nullable = false)
    private Internship internship;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "skill_id", nullable = false)
    private Skill skill;

    @Enumerated(EnumType.STRING)
    private ProficiencyLevel requiredLevel;
}
