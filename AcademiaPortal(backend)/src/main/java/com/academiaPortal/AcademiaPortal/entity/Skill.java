
package com.academiaPortal.AcademiaPortal.entity;

import java.util.List;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;
import lombok.NoArgsConstructor;

@Entity
@Table(name = "skills")
@Getter
@Setter
@NoArgsConstructor
public class Skill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String skillName;

    private String category;

    @OneToMany(mappedBy = "skill")
    private List<StudentSkill> studentSkills;

    @OneToMany(mappedBy = "skill")
    private List<InternshipSkill> internshipSkills;

    @OneToMany(mappedBy = "skill")
    private List<ResumeSkill> resumeSkills;
}
