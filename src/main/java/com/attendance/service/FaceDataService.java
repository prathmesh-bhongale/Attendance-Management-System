
package com.attendance.attendance_management.service;

import java.util.List;

import org.opencv.core.CvType;
import org.opencv.core.Mat;
import org.springframework.stereotype.Service;

import com.attendance.attendance_management.entity.FaceData;
import com.attendance.attendance_management.repository.EmployeeRepository;
import com.attendance.attendance_management.repository.FaceDataRepository;

@Service
public class FaceDataService {

    private final FaceDataRepository faceDataRepository;
    private final EmployeeRepository employeeRepository;

    public FaceDataService(
            FaceDataRepository faceDataRepository,
            EmployeeRepository employeeRepository) {

        this.faceDataRepository = faceDataRepository;
        this.employeeRepository = employeeRepository;
    }

    // Existing registration method
    public FaceData registerFace(FaceData faceData) {

        if (!employeeRepository.existsById(faceData.getEmployeeId())) {
            throw new RuntimeException("Employee not found!");
        }

        if (faceDataRepository.existsByEmployeeId(faceData.getEmployeeId())) {
            throw new RuntimeException("Face already registered for this employee!");
        }

        return faceDataRepository.save(faceData);
    }

    // Save actual SFace features
    public FaceData saveFaceFeature(Long employeeId, Mat feature) {

        if (!employeeRepository.existsById(employeeId)) {
            throw new RuntimeException("Employee not found!");
        }

        if (feature == null || feature.empty()) {
            throw new RuntimeException("Invalid face features!");
        }

        float[] values = new float[(int) feature.total()];
        feature.get(0, 0, values);

        StringBuilder encoding = new StringBuilder();

        for (int i = 0; i < values.length; i++) {
            if (i > 0) {
                encoding.append(",");
            }
            encoding.append(values[i]);
        }

        FaceData faceData = faceDataRepository
                .findByEmployeeId(employeeId)
                .orElse(new FaceData());

        faceData.setEmployeeId(employeeId);
        faceData.setFaceEncoding(encoding.toString());

        return faceDataRepository.save(faceData);
    }

    // Retrieve saved face features
    public Mat getFaceFeature(Long employeeId) {

        FaceData faceData = getFaceByEmployeeId(employeeId);

        String[] values = faceData.getFaceEncoding().split(",");

        float[] features = new float[values.length];

        for (int i = 0; i < values.length; i++) {
            features[i] = Float.parseFloat(values[i]);
        }

        Mat feature = new Mat(1, features.length, CvType.CV_32F);
        feature.put(0, 0, features);

        return feature;
    }

    public List<FaceData> getAllFaceData() {
        return faceDataRepository.findAll();
    }

    public FaceData getFaceByEmployeeId(Long employeeId) {
        return faceDataRepository.findByEmployeeId(employeeId)
                .orElseThrow(() ->
                        new RuntimeException("Face data not found!"));
    }
}
