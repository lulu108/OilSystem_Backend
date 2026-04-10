package com.backend.detection.mq;

import lombok.Data;

@Data
public class DetectionTaskMessage {
    private Long recordId;
    private Integer taskId;
    private String batchId;
    private String modeType;
    private String mediaType;
    private String rgbUrl;
    private String irUrl;
    private Boolean isBatch;
}
