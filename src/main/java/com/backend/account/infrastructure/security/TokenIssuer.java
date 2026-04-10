package com.backend.account.infrastructure.security;

import com.backend.common.security.JwtUtils;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Component;

import java.util.Date;

@Component
public class TokenIssuer {

    private final JwtUtils jwtUtils;

    public TokenIssuer(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    public String create(UserDetails details, Integer accountId, String username) {
        return jwtUtils.createJwt(details, accountId, username);
    }

    public Date expireTime() {
        return jwtUtils.expireTime();
    }
}
