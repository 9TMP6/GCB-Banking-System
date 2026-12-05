package com.example.Project2.security;

import com.example.Project2.entity.Account;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class CusUserDetailService implements UserDetailsService {
    private final AccountRepository repo;

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Account account = repo.findByNumberAccountAndDeleteAtIsNull(username)
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        return User.builder()
                .username(account.getNumberAccount())
                .password(account.getPasswordAccount())
                .roles(account.getRole().name())
                .disabled(account.isBlocked())
                .build();
    }
}
