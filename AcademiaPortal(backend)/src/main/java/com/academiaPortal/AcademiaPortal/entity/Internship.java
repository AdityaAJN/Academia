
package com.academiaPortal.AcademiaPortal.entity;

import java.time.LocalDate;
import java.util.List;

import com.academiaPortal.AcademiaPortal.enums.InternshipStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "internships")
@Getter
@Setter
@NoArgsConstructor
public class Internship {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;

    @Column(nullable = false)
    private String title;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String location;

    private Double cgpaCriteria;

    private Integer seats;

    private LocalDate deadline;

    @Enumerated(EnumType.STRING)
    private InternshipStatus status = InternshipStatus.DRAFT;

    @OneToMany(mappedBy = "internship",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<InternshipSkill> requiredSkills;

    @OneToMany(mappedBy = "internship",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<Application> applications;

    @OneToMany(mappedBy = "internship",
            cascade = CascadeType.ALL,
            orphanRemoval = true)
    private List<SkillGapAnalysis> skillGapAnalyses;

    @OneToMany(mappedBy = "internship")
    private List<Allocation> allocations;
}
