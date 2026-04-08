package com.backend.account.application;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import com.backend.account.infrastructure.storage.AccountAvatarStorageGateway;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

@Service
public class AccountProfileApplicationService {

    private final AccountRepository accountRepository;
    private final AccountAvatarStorageGateway accountAvatarStorageGateway;

    public AccountProfileApplicationService(AccountRepository accountRepository,
                                            AccountAvatarStorageGateway accountAvatarStorageGateway) {
        this.accountRepository = accountRepository;
        this.accountAvatarStorageGateway = accountAvatarStorageGateway;
    }

    public String uploadAvatar(Integer accountId, MultipartFile file) {
        String avatarUrl = accountAvatarStorageGateway.uploadAvatar(file);
        Account account = accountRepository.findById(accountId);
        if (account == null) {
            throw new IllegalArgumentException("account not found");
        }
        account.setPicture(avatarUrl);
        accountRepository.update(account);
        return avatarUrl;
    }
}
