
package com.attendance.attendance_management.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import com.attendance.attendance_management.entity.Student;

public interface StudentRepository extends JpaRepository<Student, Long> {

}
