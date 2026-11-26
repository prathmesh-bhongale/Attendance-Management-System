
package com.attendance.attendance_management.service;

import org.opencv.core.Mat;
import org.opencv.core.MatOfRect;
import org.opencv.core.Size;
import org.opencv.objdetect.CascadeClassifier;
import org.springframework.stereotype.Service;

@Service
public class FaceDetectionService {

    private final CascadeClassifier faceDetector;

    public FaceDetectionService() {

        String cascadePath = "src/main/resources/haarcascade_frontalface_default.xml";

        faceDetector = new CascadeClassifier(cascadePath);

        if (faceDetector.empty()) {
            throw new RuntimeException("Face detection model not loaded!");
        }
    }

    public int detectFaces(Mat image) {

        MatOfRect faces = new MatOfRect();

        faceDetector.detectMultiScale(
                image,
                faces,
                1.1,
                5,
                0,
                new Size(30, 30),
                new Size()
        );

        int faceCount = faces.toArray().length;

        faces.release();

        return faceCount;
    }
}
