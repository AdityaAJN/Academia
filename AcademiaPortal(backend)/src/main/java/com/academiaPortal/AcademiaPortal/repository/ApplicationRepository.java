
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.Application;
import com.academiaPortal.AcademiaPortal.enums.ApplicationStatus;
@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {

    List<Application> findByStudent_Id(Long studentId);

    List<Application> findByInternship_Id(Long internshipId);

    List<Application> findByStatus(ApplicationStatus status);

    boolean existsByStudent_IdAndInternship_Id(
        Long studentId, Long internshipId
    );
}
