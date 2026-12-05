package com.example.Project2.repository;

import com.example.Project2.entity.Account;
import com.example.Project2.entity.RefreshToken;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface RefreshTokenRepository extends JpaRepository<RefreshToken, String> {
    Optional<RefreshToken> findByToken(String token);

    void deleteAllByAccount(Account account);
}