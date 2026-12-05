package com.example.Project2.service;

import com.example.Project2.entity.Account;
import com.example.Project2.entity.RefreshToken;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.repository.RefreshTokenRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class RefreshTokenService {
    private final RefreshTokenRepository refreshTokenRepository;
    private static final long REFRESH_TOKEN_DAYS = 7;

    public RefreshToken createRefreshToken(Account account) {
        RefreshToken refreshToken = RefreshToken.builder()
                .account(account)
                .token(UUID.randomUUID().toString())
                .expiryDate(Instant.now().plus(REFRESH_TOKEN_DAYS, ChronoUnit.DAYS))
                .revoked(false)
                .build();
        return refreshTokenRepository.save(refreshToken);
    }

    public RefreshToken verifyAndRotate(String token) {
        RefreshToken existingToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new MyException(APIResponseCode.TOKEN_UNVALIDATE.getCode(), "Refresh token not found!"));

        if (existingToken.isRevoked() || existingToken.isExpired()) {
            refreshTokenRepository.delete(existingToken);
            throw new MyException(APIResponseCode.TOKEN_UNVALIDATE.getCode(), "Refresh token is expired or revoked!");
        }

        Account account = existingToken.getAccount();
        if (account.isBlocked() || account.getDeleteAt() != null)
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);

        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);

        return createRefreshToken(account);
    }

    public void revokeToken(String token) {
        RefreshToken existingToken = refreshTokenRepository.findByToken(token)
                .orElseThrow(() -> new MyException(APIResponseCode.TOKEN_UNVALIDATE.getCode(), "Refresh token not found!"));
        existingToken.setRevoked(true);
        refreshTokenRepository.save(existingToken);
    }
}