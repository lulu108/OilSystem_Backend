package com.backend.detection.application.dto;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

@Data
public class DetectionPythonRequest {

    @JsonProperty("mode_type")
    private String modeType;

    @JsonProperty("media_type")
    private String mediaType;

    @JsonProperty("rgb_url")
    private String rgbUrl;

    @JsonProperty("ir_url")
    private String irUrl;
}
