
package com.attendance.attendance_management.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Duration;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import org.springframework.stereotype.Service;

import com.attendance.attendance_management.entity.Attendance;
import com.attendance.attendance_management.repository.AttendanceRepository;
import com.attendance.attendance_management.repository.EmployeeRepository;

@Service
public class AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final EmployeeRepository employeeRepository;

    public AttendanceService(
            AttendanceRepository attendanceRepository,
            EmployeeRepository employeeRepository) {

        this.attendanceRepository = attendanceRepository;
        this.employeeRepository = employeeRepository;
    }

    // Check Employee Exists
    private void validateEmployee(Long employeeId) {
        if (employeeId == null || !employeeRepository.existsById(employeeId)) {
            throw new RuntimeException("Employee not found!");
        }
    }

    // Validate Date Range
    private void validateDateRange(LocalDate startDate, LocalDate endDate) {
        if (startDate == null || endDate == null || endDate.isBefore(startDate)) {
            throw new RuntimeException("Invalid date range!");
        }
    }

    // Employee Check-In
    public Attendance checkIn(Long employeeId) {

        validateEmployee(employeeId);

        LocalDate today = LocalDate.now();

        if (attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today)
                .isPresent()) {

            throw new RuntimeException(
                    "Attendance already marked today!");
        }

        Attendance attendance = new Attendance();

        attendance.setEmployeeId(employeeId);
        attendance.setAttendanceDate(today);
        attendance.setCheckInTime(LocalTime.now());
        attendance.setStatus("PRESENT");

        return attendanceRepository.save(attendance);
    }

    // Employee Check-Out
    public Attendance checkOut(Long employeeId) {

        validateEmployee(employeeId);

        LocalDate today = LocalDate.now();

        Attendance attendance = attendanceRepository
                .findByEmployeeIdAndAttendanceDate(employeeId, today)
                .orElseThrow(() ->
                        new RuntimeException("Check-in not found!"));

        if (attendance.getCheckOutTime() != null) {
            throw new RuntimeException(
                    "Check-out already completed!");
        }

        LocalTime checkOutTime = LocalTime.now();

        if (!checkOutTime.isAfter(attendance.getCheckInTime())) {
            throw new RuntimeException(
                    "Check-out time must be after check-in time!");
        }

        attendance.setCheckOutTime(checkOutTime);

        // Calculate working duration accurately using seconds
        long workingSeconds = Duration.between(
                attendance.getCheckInTime(),
                checkOutTime
        ).getSeconds();

        // Convert seconds to hours
        double workingHours = workingSeconds / 3600.0;

        // Round to 2 decimal places
        double roundedWorkingHours = BigDecimal.valueOf(workingHours)
                .setScale(2, RoundingMode.HALF_UP)
                .doubleValue();

        attendance.setWorkingHours(roundedWorkingHours);

        return attendanceRepository.save(attendance);
    }

    // Get All Attendance
    public List<Attendance> getAllAttendance() {
        return attendanceRepository.findAll();
    }

    // Get Attendance By Employee ID
    public List<Attendance> getAttendanceByEmployeeId(Long employeeId) {
        validateEmployee(employeeId);
        return attendanceRepository.findByEmployeeId(employeeId);
    }

    // Get Attendance By Date
    public List<Attendance> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByAttendanceDate(date);
    }

    // Monthly Attendance Report
    public List<Attendance> getMonthlyAttendance(
            Long employeeId, int year, int month) {

        validateEmployee(employeeId);

        if (month < 1 || month > 12) {
            throw new RuntimeException("Invalid month! Enter 1 to 12.");
        }

        if (year < 2000 || year > LocalDate.now().getYear() + 1) {
            throw new RuntimeException("Invalid year!");
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth());

        return attendanceRepository
                .findByEmployeeIdAndAttendanceDateBetween(
                        employeeId, startDate, endDate);
    }

    // All Employees Monthly Attendance
    public List<Attendance> getAllMonthlyAttendance(
            int year, int month) {

        if (month < 1 || month > 12) {
            throw new RuntimeException("Invalid month! Enter 1 to 12.");
        }

        if (year < 2000 || year > LocalDate.now().getYear() + 1) {
            throw new RuntimeException("Invalid year!");
        }

        LocalDate startDate = LocalDate.of(year, month, 1);
        LocalDate endDate = startDate.withDayOfMonth(
                startDate.lengthOfMonth());

        return attendanceRepository
                .findByAttendanceDateBetween(startDate, endDate);
    }

    // Attendance Summary Report
    public Map<String, Object> getAttendanceSummary(
            Long employeeId,
            LocalDate startDate,
            LocalDate endDate) {

        validateEmployee(employeeId);
        validateDateRange(startDate, endDate);

        List<Attendance> records =
                attendanceRepository
                        .findByEmployeeIdAndAttendanceDateBetween(
                                employeeId, startDate, endDate);

        long totalDays = ChronoUnit.DAYS.between(
                startDate, endDate) + 1;

        long presentDays = records.stream()
                .filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus()))
                .map(Attendance::getAttendanceDate)
                .distinct()
                .count();

        long absentDays = totalDays - presentDays;

        double totalWorkingHours = records.stream()
                .filter(a -> "PRESENT".equalsIgnoreCase(a.getStatus()))
                .mapToDouble(a -> a.getWorkingHours() == null
                        ? 0.0 : a.getWorkingHours())
                .sum();

        double attendancePercentage =
                (presentDays * 100.0) / totalDays;

        Map<String, Object> summary = new LinkedHashMap<>();

        summary.put("employeeId", employeeId);
        summary.put("startDate", startDate);
        summary.put("endDate", endDate);
        summary.put("totalDays", totalDays);
        summary.put("presentDays", presentDays);
        summary.put("absentDays", absentDays);
        summary.put("totalWorkingHours",
                Math.round(totalWorkingHours * 100.0) / 100.0);
        summary.put("attendancePercentage",
                Math.round(attendancePercentage * 100.0) / 100.0);

        return summary;
    }
}