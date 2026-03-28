package com.hospital.repository;

import com.hospital.entity.Doctor;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface DoctorRepository extends JpaRepository<Doctor, Long> {

    long countByDepartment_Id(Long departmentId);

    boolean existsByEmailIgnoreCase(String email);

    Optional<Doctor> findByEmailIgnoreCase(String email);

    List<Doctor> findByDepartmentId(Long departmentId);
}
