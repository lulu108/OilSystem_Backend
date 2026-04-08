package com.backend.detection.infrastructure.python;

import com.backend.detection.config.DetectionProperties;
import com.backend.detection.application.dto.DetectionPythonRequest;
import com.backend.detection.application.dto.DetectionPythonResponse;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Component
public class PythonDetectionGateway {

    private final RestTemplate restTemplate;
    private final DetectionProperties detectionProperties;

    public PythonDetectionGateway(RestTemplate restTemplate, DetectionProperties detectionProperties) {
        this.restTemplate = restTemplate;
        this.detectionProperties = detectionProperties;
    }

    public DetectionPythonResponse detect(DetectionPythonRequest request) {
        String url = resolvePythonUrl(request.getModeType());
        if (!StringUtils.hasText(url)) {
            return null;
        }
        return restTemplate.postForObject(url, request, DetectionPythonResponse.class);
    }

    public String resolvePythonUrl(String modeType) {
        if (modeType != null && modeType.equalsIgnoreCase("FUSION")) {
            return detectionProperties.getPython().getFusionUrl();
        }
        return detectionProperties.getPython().getRgbUrl();
    }
}
