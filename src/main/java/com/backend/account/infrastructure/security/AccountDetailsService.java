package com.backend.account.infrastructure.security;

import com.backend.account.domain.model.Account;
import com.backend.account.domain.repository.AccountRepository;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountDetailsService implements UserDetailsService {

    private final AccountRepository accountRepository;

    public AccountDetailsService(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String username) {
        Account account = accountRepository.findByAccountNumberOrEmail(username);
        if (account == null) {
            throw new UsernameNotFoundException("用户名或密码错误");
        }
        String roleStr = switch (account.getRole()) {
            case 0 -> "ADMIN";
            case 1 -> "DRONE";
            default -> "DRONE";
        };
        return User.withUsername(username)
                .password(account.getPassword())
                .roles(roleStr)
                .build();
    }
}
