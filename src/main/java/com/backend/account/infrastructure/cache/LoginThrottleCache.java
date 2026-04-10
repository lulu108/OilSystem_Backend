package com.backend.account.infrastructure.cache;

import com.backend.common.util.Const;
import com.backend.common.util.FlowUtils;
import org.springframework.stereotype.Component;

@Component
public class LoginThrottleCache {

    private final FlowUtils flowUtils;

    public LoginThrottleCache(FlowUtils flowUtils) {
        this.flowUtils = flowUtils;
    }

    public boolean allowVerifyCodeRequest(String ip) {
        return flowUtils.limitOnceCheck(Const.VERIFY_EMAIL_LIMIT + ip, 60);
    }
}
