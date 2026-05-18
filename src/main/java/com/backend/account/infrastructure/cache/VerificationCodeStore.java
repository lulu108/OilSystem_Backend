package com.backend.account.infrastructure.cache;

import java.util.concurrent.TimeUnit;

public interface VerificationCodeStore {

    void save(String email, int code, long timeout, TimeUnit unit);

    String get(String email);

    void delete(String email);
}
