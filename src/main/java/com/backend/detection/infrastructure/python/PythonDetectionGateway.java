package com.backend.detection.infrastructure.python;

import com.backend.detection.config.DetectionProperties;
import com.backend.detection.application.dto.DetectionPythonRequest;
import com.backend.detection.application.dto.DetectionPythonResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.client.RestTemplate;

@Component
public class PythonDetectionGateway {

    private final RestTemplate restTemplate;
    private final DetectionProperties detectionProperties;
    private final boolean detectionEnabled;

    public PythonDetectionGateway(RestTemplate restTemplate,
                                  DetectionProperties detectionProperties,
                                  @Value("${oilfield.detection-enabled:false}") boolean detectionEnabled) {
        this.restTemplate = restTemplate;
        this.detectionProperties = detectionProperties;
        this.detectionEnabled = detectionEnabled;
    }

    public DetectionPythonResponse detect(DetectionPythonRequest request) {
        if (!detectionEnabled) {
            return null;
        }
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
