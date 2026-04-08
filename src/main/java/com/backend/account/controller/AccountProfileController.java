package com.backend.account.controller;

import com.backend.account.application.AccountCredentialApplicationService;
import com.backend.account.application.AccountProfileApplicationService;
import com.backend.common.response.Result;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.CrossOrigin;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

import java.util.Map;

@RestController
@CrossOrigin
@RequestMapping("/account")
@Tag(name = "用户管理", description = "用户管理接口")
public class AccountProfileController {

    private final AccountCredentialApplicationService accountCredentialApplicationService;
    private final AccountProfileApplicationService accountProfileApplicationService;

    public AccountProfileController(AccountCredentialApplicationService accountCredentialApplicationService,
                                    AccountProfileApplicationService accountProfileApplicationService) {
        this.accountCredentialApplicationService = accountCredentialApplicationService;
        this.accountProfileApplicationService = accountProfileApplicationService;
    }

    @PostMapping("/updatePassword")
    public Result<Void> updatePassword(@RequestBody Map<String, Object> params) {
        Integer accountId = (Integer) params.get("accountId");
        String oldPassword = (String) params.get("oldPassword");
        String newPassword = (String) params.get("newPassword");
        String message = accountCredentialApplicationService.updatePassword(accountId, oldPassword, newPassword);
        return message == null ? Result.success() : Result.fail(400, message);
    }

    @PostMapping("/uploadAvatar")
    public Result<String> uploadAvatar(@RequestParam Integer accountId, @RequestParam MultipartFile file) {
        String avatarUrl = accountProfileApplicationService.uploadAvatar(accountId, file);
        return Result.success("头像上传成功", avatarUrl);
    }
}
