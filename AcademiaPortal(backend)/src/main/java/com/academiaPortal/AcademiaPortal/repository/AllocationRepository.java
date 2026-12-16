
package com.academiaPortal.AcademiaPortal.repository;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.academiaPortal.AcademiaPortal.entity.Allocation;
@Repository
public interface AllocationRepository extends JpaRepository<Allocation, Long> {

    List<Allocation> findByStudent_Id(Long studentId);

    List<Allocation> findByInternship_Id(Long internshipId);
}
