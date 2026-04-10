package com.backend.account.application;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import com.backend.account.domain.service.PasswordPolicyService;
import com.backend.account.domain.service.VerificationCodeDomainService;
import org.springframework.stereotype.Service;

@Service
public class PasswordResetApplicationService {

    private final AccountRepository accountRepository;
    private final VerificationCodeApplicationService verificationCodeApplicationService;
    private final VerificationCodeDomainService verificationCodeDomainService;
    private final PasswordPolicyService passwordPolicyService;

    public PasswordResetApplicationService(AccountRepository accountRepository,
                                           VerificationCodeApplicationService verificationCodeApplicationService,
                                           VerificationCodeDomainService verificationCodeDomainService,
                                           PasswordPolicyService passwordPolicyService) {
        this.accountRepository = accountRepository;
        this.verificationCodeApplicationService = verificationCodeApplicationService;
        this.verificationCodeDomainService = verificationCodeDomainService;
        this.passwordPolicyService = passwordPolicyService;
    }

    public String resetPassword(String email, String code, String newPassword) {
        String validationMessage = verificationCodeDomainService.validateCode(
                verificationCodeApplicationService.getStoredCode(email), code
        );
        if (validationMessage != null) {
            return validationMessage;
        }
        Account account = accountRepository.findByAccountNumberOrEmail(email);
        if (account == null) {
            return "此邮箱未注册账户";
        }
        account.setPassword(passwordPolicyService.encode(newPassword));
        if (!accountRepository.update(account)) {
            return "密码重置失败，请稍后再试";
        }
        verificationCodeApplicationService.clearCode(email);
        return null;
    }
}
