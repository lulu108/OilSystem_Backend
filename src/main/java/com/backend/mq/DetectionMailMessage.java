package com.backend.mq;

import lombok.Data;

@Data
public class DetectionMailMessage {
    private String email;
    private String resultZipUrl;
    private String taskName;
    private String batchId;
}
