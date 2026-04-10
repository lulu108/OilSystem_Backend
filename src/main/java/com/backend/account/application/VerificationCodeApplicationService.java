package com.backend.account.application;

import com.backend.account.infrastructure.cache.LoginThrottleCache;
import com.backend.account.infrastructure.cache.VerificationCodeCache;
import com.backend.account.infrastructure.messaging.VerifyCodeSender;
import org.springframework.stereotype.Service;

import java.util.Random;
import java.util.concurrent.TimeUnit;

@Service
public class VerificationCodeApplicationService {

    private final LoginThrottleCache loginThrottleCache;
    private final VerificationCodeCache verificationCodeCache;
    private final VerifyCodeSender verifyCodeSender;

    public VerificationCodeApplicationService(LoginThrottleCache loginThrottleCache,
                                              VerificationCodeCache verificationCodeCache,
                                              VerifyCodeSender verifyCodeSender) {
        this.loginThrottleCache = loginThrottleCache;
        this.verificationCodeCache = verificationCodeCache;
        this.verifyCodeSender = verifyCodeSender;
    }

    public String sendCode(String type, String email, String ip) {
        synchronized (ip.intern()) {
            if (!loginThrottleCache.allowVerifyCodeRequest(ip)) {
                return "请求频繁，请稍后再试";
            }
            int code = new Random().nextInt(89999) + 100000;
            verifyCodeSender.send(type, email, code);
            verificationCodeCache.save(email, code, 1, TimeUnit.MINUTES);
            return null;
        }
    }

    public String getStoredCode(String email) {
        return verificationCodeCache.get(email);
    }

    public void clearCode(String email) {
        verificationCodeCache.delete(email);
    }
}
