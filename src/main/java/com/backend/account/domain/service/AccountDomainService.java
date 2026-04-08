package com.backend.account.domain.service;

import com.backend.account.domain.model.Account;
import org.springframework.stereotype.Service;

@Service
public class AccountDomainService {

    public Account createAccount(String accountNumber, String username, String encodedPassword, String email, Integer role) {
        return new Account(null, username, encodedPassword, email, role, accountNumber, null);
    }
}
