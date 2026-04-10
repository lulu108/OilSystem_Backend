package com.backend.detection.mq;

import lombok.Data;

@Data
public class DetectionZipMessage {
    private Integer taskId;
    private String notifyEmail;
}
