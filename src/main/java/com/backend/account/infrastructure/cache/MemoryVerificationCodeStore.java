package com.backend.account.infrastructure.cache;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(prefix = "oilfield", name = "redis-enabled", havingValue = "false", matchIfMissing = true)
public class MemoryVerificationCodeStore implements VerificationCodeStore {

    private final Map<String, Entry> codes = new ConcurrentHashMap<>();

    @Override
    public void save(String email, int code, long timeout, TimeUnit unit) {
        long expiresAt = Instant.now().toEpochMilli() + unit.toMillis(timeout);
        codes.put(email, new Entry(String.valueOf(code), expiresAt));
    }

    @Override
    public String get(String email) {
        Entry entry = codes.get(email);
        if (entry == null) {
            return null;
        }
        if (Instant.now().toEpochMilli() >= entry.expiresAt()) {
            codes.remove(email);
            return null;
        }
        return entry.code();
    }

    @Override
    public void delete(String email) {
        codes.remove(email);
    }

    private record Entry(String code, long expiresAt) {
    }
}
