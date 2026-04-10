package com.backend.account.application;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import org.springframework.stereotype.Service;

@Service
public class AuthenticationApplicationService {

    private final AccountRepository accountRepository;

    public AuthenticationApplicationService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    public Account findAccountByPrincipal(String principal) {
        return accountRepository.findByAccountNumberOrEmail(principal);
    }
}
