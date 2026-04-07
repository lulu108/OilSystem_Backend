package com.backend.service;

import org.springframework.web.multipart.MultipartFile;

public interface TaskSummaryService {

    String generateSummary(Integer taskId);
}
