
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.Internship;
import com.academiaPortal.AcademiaPortal.enums.InternshipStatus;
@Repository
public interface InternshipRepository extends JpaRepository<Internship, Long> {

    List<Internship> findByCompany_Id(Long companyId);

    List<Internship> findByStatus(InternshipStatus status);
}
