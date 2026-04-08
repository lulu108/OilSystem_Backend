package com.backend.account.infrastructure.persistence;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import com.backend.account.infrastructure.persistence.mapper.AccountMapper;
import org.springframework.stereotype.Service;

@Service
public class AccountRepositoryImpl extends ServiceImpl<AccountMapper, Account> implements AccountRepository {

    @Override
    public Account findById(Integer accountId) {
        return this.getById(accountId);
    }

    @Override
    public boolean update(Account account) {
        return this.updateById(account);
    }

    @Override
    public Account findByAccountNumberOrEmail(String text) {
        return this.lambdaQuery()
                .eq(Account::getAccountNumber, text)
                .or()
                .eq(Account::getEmail, text)
                .one();
    }

    @Override
    public boolean existsByAccountNumber(String accountNumber) {
        return this.lambdaQuery().eq(Account::getAccountNumber, accountNumber).exists();
    }

    @Override
    public boolean existsByEmail(String email) {
        return this.lambdaQuery().eq(Account::getEmail, email).exists();
    }

    @Override
    public boolean save(Account account) {
        return super.save(account);
    }
}
