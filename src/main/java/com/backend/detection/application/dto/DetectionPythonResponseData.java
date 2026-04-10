package com.backend.detection.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DetectionPythonResponseData {

    @JsonProperty("result_rgb_url")
    private String resultRgbUrl;

    @JsonProperty("result_ir_url")
    private String resultIrUrl;

    @JsonProperty("result_fusion_url")
    private String resultFusionUrl;

    @JsonProperty("json_result_url")
    private String jsonResultUrl;

    @JsonProperty("detect_count")
    private Integer detectCount;
}
