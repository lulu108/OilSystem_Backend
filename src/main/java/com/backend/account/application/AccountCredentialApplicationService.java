package com.backend.account.application;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import com.backend.account.domain.service.PasswordPolicyService;
import org.springframework.stereotype.Service;

@Service
public class AccountCredentialApplicationService {

    private final AccountRepository accountRepository;
    private final PasswordPolicyService passwordPolicyService;

    public AccountCredentialApplicationService(AccountRepository accountRepository,
                                               PasswordPolicyService passwordPolicyService) {
        this.accountRepository = accountRepository;
        this.passwordPolicyService = passwordPolicyService;
    }

    public String updatePassword(Integer accountId, String oldPassword, String newPassword) {
        Account account = accountRepository.findById(accountId);
        if (account == null) {
            return "账户不存在";
        }
        if (!passwordPolicyService.matches(oldPassword, account.getPassword())) {
            return "旧密码错误";
        }
        account.setPassword(passwordPolicyService.encode(newPassword));
        return accountRepository.update(account) ? null : "密码更新失败，请稍后再试";
    }
}
