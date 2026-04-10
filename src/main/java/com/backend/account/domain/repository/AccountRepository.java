package com.backend.account.domain.repository;

import com.backend.account.domain.model.Account;

public interface AccountRepository {

    Account findById(Integer accountId);

    boolean update(Account account);

    Account findByAccountNumberOrEmail(String text);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByEmail(String email);

    boolean save(Account account);
}
