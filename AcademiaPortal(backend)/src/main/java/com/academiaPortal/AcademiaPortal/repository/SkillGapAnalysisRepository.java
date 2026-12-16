
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.SkillGapAnalysis;
@Repository
public interface SkillGapAnalysisRepository extends JpaRepository<SkillGapAnalysis, Long> {

    List<SkillGapAnalysis> findByStudent_Id(Long studentId);

    List<SkillGapAnalysis> findByInternship_Id(Long internshipId);
}
