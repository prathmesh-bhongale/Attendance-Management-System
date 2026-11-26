
package com.attendance.attendance_management.service;

import org.opencv.core.Mat;
import org.opencv.core.Size;
import org.opencv.objdetect.FaceDetectorYN;
import org.opencv.objdetect.FaceRecognizerSF;
import org.springframework.stereotype.Service;

@Service
public class FaceRecognitionService {

    private final FaceDetectorYN faceDetector;
    private final FaceRecognizerSF faceRecognizer;

    public FaceRecognitionService() {

        String yunetModel =
                "models/face_detection_yunet_2023mar.onnx";

        String sfaceModel =
                "models/face_recognition_sface_2021dec.onnx";

        faceDetector = FaceDetectorYN.create(
                yunetModel,
                "",
                new Size(320, 320),
                0.6f,
                0.3f,
                5000
        );

        faceRecognizer = FaceRecognizerSF.create(sfaceModel, "");

        if (faceDetector == null || faceRecognizer == null) {
            throw new RuntimeException(
                    "Face recognition models could not be loaded!");
        }
    }

    public Mat getFaceFeature(Mat image) {

        if (image == null || image.empty()) {
            throw new RuntimeException("Invalid image!");
        }

        faceDetector.setInputSize(image.size());

        Mat faces = new Mat();

        faceDetector.detect(image, faces);

        if (faces.rows() == 0) {
            faces.release();
            throw new RuntimeException("No face detected!");
        }

        if (faces.rows() > 1) {
            faces.release();
            throw new RuntimeException(
                    "Multiple faces detected! Please upload one face.");
        }

        Mat alignedFace = new Mat();

        faceRecognizer.alignCrop(image, faces, alignedFace);

        Mat feature = new Mat();

        faceRecognizer.feature(alignedFace, feature);

        faces.release();
        alignedFace.release();

        return feature;
    }

    public double compareFaces(Mat firstFeature, Mat secondFeature) {

        return faceRecognizer.match(
                firstFeature,
                secondFeature,
                FaceRecognizerSF.FR_COSINE
        );
    }
}

