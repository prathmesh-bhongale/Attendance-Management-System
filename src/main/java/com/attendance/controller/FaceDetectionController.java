
package com.attendance.attendance_management.controller;

import java.io.IOException;

import org.opencv.core.Mat;
import org.opencv.imgcodecs.Imgcodecs;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.attendance.attendance_management.service.FaceDetectionService;

@RestController
@RequestMapping("/api/face-detection")
public class FaceDetectionController {

    private final FaceDetectionService faceDetectionService;

    public FaceDetectionController(FaceDetectionService faceDetectionService) {
        this.faceDetectionService = faceDetectionService;
    }

    @PostMapping("/detect")
    public ResponseEntity<String> detectFace(
            @RequestParam("image") MultipartFile image) throws IOException {

        String fileName = "face_detection_temp.jpg";

        java.nio.file.Files.write(
                java.nio.file.Path.of(fileName),
                image.getBytes()
        );

        Mat inputImage = Imgcodecs.imread(fileName);

        if (inputImage.empty()) {
            return ResponseEntity.badRequest()
                    .body("Invalid image!");
        }

        int faceCount = faceDetectionService.detectFaces(inputImage);

        inputImage.release();

        try {
            java.nio.file.Files.deleteIfExists(
                    java.nio.file.Path.of(fileName));
        } catch (IOException ex) {
            // Temporary file cleanup failed
        }
        return ResponseEntity.ok(
                "Number of faces detected: " + faceCount);
    }
}
