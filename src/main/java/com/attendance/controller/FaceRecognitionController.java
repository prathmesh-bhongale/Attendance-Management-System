
package com.attendance.attendance_management.controller;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Map;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.attendance.attendance_management.entity.FaceData;
import com.attendance.attendance_management.service.AttendanceService;
import com.attendance.attendance_management.service.FaceDataService;
import com.attendance.attendance_management.service.FaceRecognitionService;

@RestController
@RequestMapping("/api/face-recognition")
public class FaceRecognitionController {

    private static final double COSINE_THRESHOLD = 0.363;

    private final FaceRecognitionService faceRecognitionService;
    private final FaceDataService faceDataService;
    private final AttendanceService attendanceService;

    public FaceRecognitionController(
            FaceRecognitionService faceRecognitionService,
            FaceDataService faceDataService,
            AttendanceService attendanceService) {

        this.faceRecognitionService = faceRecognitionService;
        this.faceDataService = faceDataService;
        this.attendanceService = attendanceService;
    }

    @PostMapping("/register/{employeeId}")
    public ResponseEntity<String> registerFace(
            @PathVariable Long employeeId,
            @RequestParam("image") MultipartFile image) throws IOException {

        Path tempFile = Files.createTempFile("face-register-", ".jpg");

        try {
            Files.write(tempFile, image.getBytes());

            Mat inputImage = Imgcodecs.imread(tempFile.toString());

            try {
                if (inputImage.empty()) {
                    return ResponseEntity.badRequest().body("Invalid image!");
                }

                Mat feature = faceRecognitionService.getFaceFeature(inputImage);

                try {
                    faceDataService.saveFaceFeature(employeeId, feature);
                } finally {
                    feature.release();
                }

                return ResponseEntity.ok(
                        "Face registered successfully for employee: " + employeeId);

            } finally {
                inputImage.release();
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }

    @PostMapping("/recognize-check-in")
    public ResponseEntity<?> recognizeAndCheckIn(
            @RequestParam("image") MultipartFile image) throws IOException {

        Path tempFile = Files.createTempFile("face-recognize-", ".jpg");

        try {
            Files.write(tempFile, image.getBytes());

            Mat inputImage = Imgcodecs.imread(tempFile.toString());

            try {
                if (inputImage.empty()) {
                    return ResponseEntity.badRequest()
                            .body("Invalid image!");
                }

                Mat uploadedFeature =
                        faceRecognitionService.getFaceFeature(inputImage);

                try {
                    List<FaceData> allFaces = faceDataService.getAllFaceData();

                    if (allFaces.isEmpty()) {
                        return ResponseEntity.status(HttpStatus.NOT_FOUND)
                                .body("No registered faces found!");
                    }

                    Long matchedEmployeeId = null;
                    double bestScore = -1.0;

                    for (FaceData faceData : allFaces) {

                        Mat storedFeature = faceDataService.getFaceFeature(
                                faceData.getEmployeeId());

                        try {
                            double score = faceRecognitionService.compareFaces(
                                    uploadedFeature, storedFeature);

                            if (score > bestScore) {
                                bestScore = score;
                                matchedEmployeeId = faceData.getEmployeeId();
                            }

                        } finally {
                            storedFeature.release();
                        }
                    }

                    if (matchedEmployeeId == null
                            || bestScore < COSINE_THRESHOLD) {

                        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                                .body("Face not recognized!");
                    }

                    var attendance =
                            attendanceService.checkIn(matchedEmployeeId);

                    return ResponseEntity.ok(Map.of(
                            "message", "Face recognized! Check-in successful.",
                            "employeeId", matchedEmployeeId,
                            "similarity", bestScore,
                            "attendance", attendance
                    ));

                } finally {
                    uploadedFeature.release();
                }

            } finally {
                inputImage.release();
            }

        } finally {
            Files.deleteIfExists(tempFile);
        }
    }
}
