package com.backend.detection.infrastructure.progress;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
public class TaskProgressCache {

    private final StringRedisTemplate stringRedisTemplate;
    private final Map<String, Integer> memoryValues = new ConcurrentHashMap<>();

    public TaskProgressCache(ObjectProvider<StringRedisTemplate> stringRedisTemplateProvider) {
        this.stringRedisTemplate = stringRedisTemplateProvider.getIfAvailable();
    }

    public void initialize(String batchId, int total) {
        if (stringRedisTemplate == null) {
            memoryValues.put(totalKey(batchId), total);
            memoryValues.put(finishedKey(batchId), 0);
            return;
        }
        stringRedisTemplate.opsForValue().set(totalKey(batchId), String.valueOf(total), 1, TimeUnit.DAYS);
        stringRedisTemplate.opsForValue().set(finishedKey(batchId), "0", 1, TimeUnit.DAYS);
    }

    public Long incrementFinished(String batchId) {
        if (stringRedisTemplate == null) {
            return Long.valueOf(memoryValues.merge(finishedKey(batchId), 1, Integer::sum));
        }
        return stringRedisTemplate.opsForValue().increment(finishedKey(batchId));
    }

    public int getFinished(String batchId) {
        if (stringRedisTemplate == null) {
            return memoryValues.getOrDefault(finishedKey(batchId), 0);
        }
        return parseInt(stringRedisTemplate.opsForValue().get(finishedKey(batchId)));
    }

    public int getTotal(String batchId) {
        if (stringRedisTemplate == null) {
            return memoryValues.getOrDefault(totalKey(batchId), 0);
        }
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
