
package com.attendance.attendance_management.exception;

import java.time.LocalDateTime;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<Map<String, Object>> handleRuntimeException(
            RuntimeException ex) {

        String message = ex.getMessage();

        HttpStatus status;

        if ("Employee not found!".equals(message)
                || "Check-in not found!".equals(message)) {

            status = HttpStatus.NOT_FOUND;

        } else if ("Attendance already marked today!".equals(message)
                || "Check-out already completed!".equals(message)) {

            status = HttpStatus.CONFLICT;

        } else {
            status = HttpStatus.BAD_REQUEST;
        }

        Map<String, Object> error = Map.of(
                "timestamp", LocalDateTime.now().toString(),
                "status", status.value(),
                "error", status.getReasonPhrase(),
                "message", message
        );

        return ResponseEntity.status(status).body(error);
    }
}
