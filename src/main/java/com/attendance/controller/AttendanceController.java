package com.attendance.attendance_management.controller;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.attendance.attendance_management.entity.Attendance;
import com.attendance.attendance_management.service.AttendanceService;

@RestController
@RequestMapping("/api/attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    public AttendanceController(AttendanceService attendanceService) {
        this.attendanceService = attendanceService;
    }

    // Employee Check-In
    @PostMapping("/check-in/{employeeId}")
    public Attendance checkIn(@PathVariable Long employeeId) {
        return attendanceService.checkIn(employeeId);
    }

    // Employee Check-Out
    @PutMapping("/check-out/{employeeId}")
    public Attendance checkOut(@PathVariable Long employeeId) {
        return attendanceService.checkOut(employeeId);
    }

    // Get All Attendance
    @GetMapping
    public List<Attendance> getAllAttendance() {
        return attendanceService.getAllAttendance();
    }

    // Get Attendance By Employee ID
    @GetMapping("/employee/{employeeId}")
    public List<Attendance> getAttendanceByEmployeeId(
            @PathVariable Long employeeId) {
        return attendanceService.getAttendanceByEmployeeId(employeeId);
    }

    // Get Attendance By Date
    @GetMapping("/date/{date}")
    public List<Attendance> getAttendanceByDate(
            @PathVariable
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return attendanceService.getAttendanceByDate(date);
    }

    // Monthly Attendance Report By Employee
    @GetMapping("/monthly/{employeeId}/{year}/{month}")
    public List<Attendance> getMonthlyAttendance(
            @PathVariable Long employeeId,
            @PathVariable int year,
            @PathVariable int month) {

        return attendanceService.getMonthlyAttendance(
                employeeId, year, month);
    }

    // All Employees Monthly Attendance Report
    @GetMapping("/monthly/all/{year}/{month}")
    public List<Attendance> getAllMonthlyAttendance(
            @PathVariable int year,
            @PathVariable int month) {

        return attendanceService.getAllMonthlyAttendance(year, month);
    }

    // Attendance Summary Report
    @GetMapping("/summary/{employeeId}")
    public Map<String, Object> getAttendanceSummary(
            @PathVariable Long employeeId,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate) {

        return attendanceService.getAttendanceSummary(
                employeeId, startDate, endDate);
    }
}


