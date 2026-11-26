
package com.attendance.attendance_management.repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import com.attendance.attendance_management.entity.Attendance;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    List<Attendance> findByAttendanceDate(LocalDate attendanceDate);

    List<Attendance> findByEmployeeId(Long employeeId);

    Optional<Attendance> findByEmployeeIdAndAttendanceDate(
            Long employeeId, LocalDate attendanceDate);

    // Monthly Attendance Report
    List<Attendance> findByEmployeeIdAndAttendanceDateBetween(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate);

    // Get Attendance Between Two Dates
    List<Attendance> findByAttendanceDateBetween(
            LocalDate startDate,
            LocalDate endDate);

    // Attendance Summary By Employee And Date Range
    List<Attendance> findByEmployeeIdAndAttendanceDateBetweenAndStatus(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate,
            String status);

    // Attendance Summary By Date Range And Status
    List<Attendance> findByAttendanceDateBetweenAndStatus(
            LocalDate startDate,
            LocalDate endDate,
            String status);
}

