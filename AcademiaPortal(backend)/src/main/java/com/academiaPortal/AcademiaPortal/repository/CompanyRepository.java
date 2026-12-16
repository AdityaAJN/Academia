
package com.academiaPortal.AcademiaPortal.repository;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.Company;
@Repository
public interface CompanyRepository extends JpaRepository<Company, Long> {

    Optional<Company> findByUser_Id(Long userId);
}
