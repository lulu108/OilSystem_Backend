package com.backend.detection.infrastructure.progress;

import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.concurrent.TimeUnit;

@Component
public class TaskProgressCache {

    private final StringRedisTemplate stringRedisTemplate;

    public TaskProgressCache(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    public void initialize(String batchId, int total) {
        stringRedisTemplate.opsForValue().set(totalKey(batchId), String.valueOf(total), 1, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set(finishedKey(batchId), "0", 1, TimeUnit.DAYS);
    }

    public Long incrementFinished(String batchId) {
        return stringRedisTemplate.opsForValue().increment(finishedKey(batchId));
    }

    public int getFinished(String batchId) {
        return parseInt(stringRedisTemplate.opsForValue().get(finishedKey(batchId)));
    }

    public int getTotal(String batchId) {
        return parseInt(stringRedisTemplate.opsForValue().get(totalKey(batchId)));
    }

    private int parseInt(String value) {
        if (!StringUtils.hasText(value)) {
            return 0;
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            return 0;
        }
    }

    private String totalKey(String batchId) {
        return "task:" + batchId + ":total";
    }

    private String finishedKey(String batchId) {
        return "task:" + batchId + ":finished";
    }
}
