
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.StudentSkill;
@Repository
public interface StudentSkillRepository extends JpaRepository<StudentSkill, Long> {

    List<StudentSkill> findByStudent_Id(Long studentId);

    boolean existsByStudent_IdAndSkill_Id(Long studentId, Long skillId);
}
