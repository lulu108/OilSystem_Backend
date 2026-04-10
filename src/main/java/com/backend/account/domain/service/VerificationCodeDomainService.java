package com.backend.account.domain.service;

import org.springframework.stereotype.Service;

@Service
public class VerificationCodeDomainService {

    public String validateCode(String storedCode, String requestCode) {
        if (storedCode == null) {
            return "验证码已过期，请重新请求";
        }
        if (!storedCode.equals(requestCode)) {
            return "验证码错误，请检查";
        }
        return null;
    }
}
