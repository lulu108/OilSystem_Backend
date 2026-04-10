package com.backend.account.application;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import com.backend.account.domain.service.AccountDomainService;
import com.backend.account.domain.service.PasswordPolicyService;
import com.backend.account.domain.service.VerificationCodeDomainService;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class RegistrationApplicationService {

    private final AccountRepository accountRepository;
    private final PasswordPolicyService passwordPolicyService;
    private final VerificationCodeApplicationService verificationCodeApplicationService;
    private final VerificationCodeDomainService verificationCodeDomainService;
    private final AccountDomainService accountDomainService;

    public RegistrationApplicationService(AccountRepository accountRepository,
                                          PasswordPolicyService passwordPolicyService,
                                          VerificationCodeApplicationService verificationCodeApplicationService,
                                          VerificationCodeDomainService verificationCodeDomainService,
                                          AccountDomainService accountDomainService) {
        this.accountRepository = accountRepository;
        this.passwordPolicyService = passwordPolicyService;
        this.verificationCodeApplicationService = verificationCodeApplicationService;
        this.verificationCodeDomainService = verificationCodeDomainService;
        this.accountDomainService = accountDomainService;
    }

    public String registerAccount(String accountNumber, String username, String password, String email, String code, Integer role) {
        String validationMessage = verificationCodeDomainService.validateCode(
                verificationCodeApplicationService.getStoredCode(email), code
        );
        if (validationMessage != null) {
            return "验证码不正确或已过期";
        }
        if (accountRepository.existsByAccountNumber(accountNumber)) {
            return "用户已注册";
        }
        if (accountRepository.existsByEmail(email)) {
            return "邮箱已被注册";
        }

        Account account = accountDomainService.createAccount(
                accountNumber,
                username,
                passwordPolicyService.encode(password),
                email,
                role
        );

        try {
            if (!accountRepository.save(account)) {
                return "注册失败，请稍后重试";
            }
        } catch (DataIntegrityViolationException ex) {
            if (ex.getMessage() != null && ex.getMessage().contains("account_number")) {
                return "accountNumber 超出数据库字段长度限制";
            }
            return "注册失败，请稍后重试";
        }

        verificationCodeApplicationService.clearCode(email);
        return null;
    }
}
