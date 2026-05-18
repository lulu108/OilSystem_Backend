package com.backend.account.infrastructure.cache;

import com.backend.common.util.Const;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Component;

import java.util.concurrent.TimeUnit;

@Component
@ConditionalOnProperty(prefix = "oilfield", name = "redis-enabled", havingValue = "true")
public class RedisVerificationCodeStore implements VerificationCodeStore {

    private final StringRedisTemplate stringRedisTemplate;

    public RedisVerificationCodeStore(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public void save(String email, int code, long timeout, TimeUnit unit) {
        stringRedisTemplate.opsForValue().set(Const.VERIFY_EMAIL_DATA + email, String.valueOf(code), timeout, unit);
    }

    @Override
    public String get(String email) {
        return stringRedisTemplate.opsForValue().get(Const.VERIFY_EMAIL_DATA + email);
    }

    @Override
    public void delete(String email) {
        stringRedisTemplate.delete(Const.VERIFY_EMAIL_DATA + email);
    }
}
