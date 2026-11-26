package com.attendance.attendance_management.dto;

public class FaceRecognitionResponse {

    private Long employeeId;
    private String employeeName;
    private double similarity;
    private String message;

    public FaceRecognitionResponse() {
    }

    public FaceRecognitionResponse(
            Long employeeId,
            String employeeName,
            double similarity,
            String message) {

        this.employeeId = employeeId;
        this.employeeName = employeeName;
        this.similarity = similarity;
        this.message = message;
    }

    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public double getSimilarity() {
        return similarity;
    }

    public void setSimilarity(double similarity) {
        this.similarity = similarity;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }
}