package com.example.Project2.service;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

@Service
public class AccountAuth {
    public Authentication getAuth() {
        return SecurityContextHolder.getContext().getAuthentication();
    }
}
