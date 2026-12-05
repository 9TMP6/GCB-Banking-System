package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.UserRequest.LoginRequest;
import com.example.Project2.dto.UserRequest.RefreshTokenRequest;
import com.example.Project2.dto.UserResponse.LoginResponse;
import com.example.Project2.entity.Account;
import com.example.Project2.entity.RefreshToken;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.security.JWTService;
import com.example.Project2.service.RefreshTokenService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequiredArgsConstructor
@RequestMapping("/auth")
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final AccountRepository accountRepository;
    private final JWTService jwtService;
    private final RefreshTokenService refreshTokenService;

    @PostMapping("/login")
    public ResponseEntity<APIResponse<LoginResponse>> login(@RequestBody LoginRequest request) {
        authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.numberAccount(), request.password())
        );

        Account account = accountRepository.findByNumberAccountAndDeleteAtIsNull(request.numberAccount())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));

        String token = jwtService.createToken(account.getNumberAccount(), account.getRole().name());
        LoginResponse ans = new LoginResponse(
                token,
                account.getNumberAccount(),
                refreshTokenService.createRefreshToken(account).getToken());
        return ResponseEntity.ok(APIResponse.success(ans, "Login is successful!"));
    }

    @PostMapping("/refresh")
    public ResponseEntity<APIResponse<LoginResponse>> refresh(@RequestBody RefreshTokenRequest request) {
        RefreshToken refreshToken = refreshTokenService.verifyAndRotate(request.refreshToken());
        Account account = refreshToken.getAccount();
        String token = jwtService.createToken(account.getNumberAccount(), account.getRole().name());
        LoginResponse ans = new LoginResponse(
                token,
                account.getNumberAccount(),
                refreshToken.getToken());
        return ResponseEntity.ok(APIResponse.success(ans, "Login is successful!"));
    }

    @PostMapping("/logout")
    public ResponseEntity<APIResponse<Void>> logout(@RequestBody RefreshTokenRequest request) {
        refreshTokenService.revokeToken(request.refreshToken());
        return ResponseEntity.ok(APIResponse.success(null, "Logout is successful!"));
    }
}