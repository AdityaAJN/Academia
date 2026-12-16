
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.InternshipSkill;
@Repository
public interface InternshipSkillRepository extends JpaRepository<InternshipSkill, Long> {

    List<InternshipSkill> findByInternship_Id(Long internshipId);
}

