package com.backend.account.application;

import com.backend.account.infrastructure.cache.LoginThrottleCache;
import com.backend.account.infrastructure.cache.VerificationCodeStore;
import com.backend.account.infrastructure.messaging.VerifyCodeSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class VerificationCodeApplicationService {

    private final LoginThrottleCache loginThrottleCache;
    private final VerificationCodeStore verificationCodeStore;
    private final VerifyCodeSender verifyCodeSender;

    public VerificationCodeApplicationService(LoginThrottleCache loginThrottleCache,
                                              VerificationCodeStore verificationCodeStore,
                                              VerifyCodeSender verifyCodeSender) {
        this.loginThrottleCache = loginThrottleCache;
        this.verificationCodeStore = verificationCodeStore;
        this.verifyCodeSender = verifyCodeSender;
    }

    public String sendCode(String type, String email, String ip) {
        synchronized (ip.intern()) {
            if (!loginThrottleCache.allowVerifyCodeRequest(ip)) {
                return "请求频繁，请稍后再试";
            }
            int code = new Random().nextInt(89999) + 100000;
            verifyCodeSender.send(type, email, code);
            verificationCodeStore.save(email, code, 1, TimeUnit.MINUTES);
            return null;
        }
    }

    public String getStoredCode(String email) {
        return verificationCodeStore.get(email);
    }

    public void clearCode(String email) {
        verificationCodeStore.delete(email);
    }
}
