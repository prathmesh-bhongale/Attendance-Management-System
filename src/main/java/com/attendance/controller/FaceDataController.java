
package com.attendance.attendance_management.controller;

import java.io.IOException;
import java.util.Map;

import org.opencv.core.Mat;
import org.opencv.core.MatOfByte;
import org.opencv.imgcodecs.Imgcodecs;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import com.attendance.attendance_management.entity.FaceData;
import com.attendance.attendance_management.service.FaceDataService;
import com.attendance.attendance_management.service.FaceRecognitionService;

@RestController
@RequestMapping("/api/faces")
public class FaceDataController {

    private final FaceDataService faceDataService;
    private final FaceRecognitionService faceRecognitionService;

    public FaceDataController(
            FaceDataService faceDataService,
            FaceRecognitionService faceRecognitionService) {

        this.faceDataService = faceDataService;
        this.faceRecognitionService = faceRecognitionService;
    }

    @PostMapping("/register")
    public ResponseEntity<FaceData> registerFace(
            @RequestBody FaceData faceData) {

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(faceDataService.registerFace(faceData));
    }

    // Register actual face from uploaded image
    @PostMapping(
        value = "/register-image",
        consumes = MediaType.MULTIPART_FORM_DATA_VALUE
    )
    public ResponseEntity<Map<String, Object>> registerFaceImage(
            @RequestParam Long employeeId,
            @RequestParam("image") MultipartFile image)
            throws IOException {

        if (image.isEmpty()) {
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Please upload an image!"));
        }

        MatOfByte imageBytes = new MatOfByte(image.getBytes());
        Mat inputImage = Imgcodecs.imdecode(
                imageBytes,
                Imgcodecs.IMREAD_COLOR
        );

        imageBytes.release();

        if (inputImage.empty()) {
            inputImage.release();
            return ResponseEntity.badRequest()
                    .body(Map.of("message", "Invalid image!"));
        }

        try {
            Mat feature = faceRecognitionService.getFaceFeature(inputImage);

            try {
                FaceData savedData =
                        faceDataService.saveFaceFeature(employeeId, feature);

                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of(
                                "message", "Face registered successfully!",
                                "employeeId", savedData.getEmployeeId()
                        ));

            } finally {
                feature.release();
            }

        } finally {
            inputImage.release();
        }
    }

    @GetMapping
    public ResponseEntity<?> getAllFaces() {
        return ResponseEntity.ok(faceDataService.getAllFaceData());
    }

    @GetMapping("/employee/{employeeId}")
    public ResponseEntity<FaceData> getFaceByEmployeeId(
            @PathVariable Long employeeId) {

        return ResponseEntity.ok(
                faceDataService.getFaceByEmployeeId(employeeId));
    }
}


