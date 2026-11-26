
package com.attendance.attendance_management.repository;

import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.attendance_management.entity.FaceData;

@Repository
public interface FaceDataRepository extends JpaRepository<FaceData, Long> {

    Optional<FaceData> findByEmployeeId(Long employeeId);

    boolean existsByEmployeeId(Long employeeId);
}
