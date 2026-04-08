package com.backend.detection.application.dto;

import lombok.Data;

@Data
public class DetectionPythonResponse {
    private Integer code;
    private DetectionPythonResponseData data;
}
