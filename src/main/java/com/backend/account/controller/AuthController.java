package com.backend.account.controller;

import com.backend.account.application.PasswordResetApplicationService;
import com.backend.account.application.RegistrationApplicationService;
import com.backend.account.application.VerificationCodeApplicationService;
import com.backend.common.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/auth")
@Tag(name = "权限认证", description = "用户权限认证接口")
public class AuthController {

    private final VerificationCodeApplicationService verificationCodeApplicationService;
    private final RegistrationApplicationService registrationApplicationService;
    private final PasswordResetApplicationService passwordResetApplicationService;

    public AuthController(VerificationCodeApplicationService verificationCodeApplicationService,
                          RegistrationApplicationService registrationApplicationService,
                          PasswordResetApplicationService passwordResetApplicationService) {
        this.verificationCodeApplicationService = verificationCodeApplicationService;
        this.registrationApplicationService = registrationApplicationService;
        this.passwordResetApplicationService = passwordResetApplicationService;
    }

    @GetMapping("/askcode")
    public Result<Void> askVerifyCode(@RequestParam String email,
                                      @RequestParam String type,
                                      HttpServletRequest request) {
        String message = verificationCodeApplicationService.sendCode(type, email, request.getRemoteAddr());
        return message == null ? Result.success() : Result.fail(400, message);
    }

    @PostMapping("/register")
    public Result<Void> registerAccount(@RequestParam String accountNumber,
                                        @RequestParam String username,
                                        @RequestParam String password,
                                        @RequestParam String email,
                                        @RequestParam String code,
                                        @RequestParam Integer role) {
        String message = registrationApplicationService.registerAccount(
                accountNumber, username, password, email, code, role
        );
        return message == null ? Result.success() : Result.fail(400, message);
    }

    @PostMapping("/reset_password")
    public Result<Void> resetPassword(@RequestParam String email,
                                      @RequestParam String code,
                                      @RequestParam String password) {
        String message = passwordResetApplicationService.resetPassword(email, code, password);
        return message == null ? Result.success() : Result.fail(400, message);
    }
}
