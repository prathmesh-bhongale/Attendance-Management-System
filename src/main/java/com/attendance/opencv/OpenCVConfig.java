
package com.attendance.attendance_management.opencv;

import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenCVConfig {

    static {
        nu.pattern.OpenCV.loadLocally();
    }
}

