package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.AdminRequest.*;
import com.example.Project2.dto.AdminResponse.AdAccountResponse;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.*;
import com.example.Project2.dto.UserResponse.AccountResponse;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.service.AccountService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/accounts")
public class AccountController {
    private final AccountService service;


    @PostMapping("/register")
    public ResponseEntity<APIResponse<AccountResponse>> createAccount(@RequestBody @Valid AccountRequest request) {
        AccountResponse ans = service.createAccount(request);
        return ResponseEntity.ok(APIResponse.success(ans, "Register is successful!"));
    }

    @PutMapping("/me")
    public ResponseEntity<APIResponse<AccountResponse>> updateAccount(@RequestBody @Valid AccountUpdateRequest request) {
        AccountResponse ans = service.updateAccount(request, request.passwordAccount());
        return ResponseEntity.ok(APIResponse.success(ans, "Update is successful!"));
    }

    @DeleteMapping("/me")
    public ResponseEntity<APIResponse<Void>> deleteAccount(@RequestBody PasswordRequest request) {
        service.deleteAccount(request.password());
        return ResponseEntity.ok(APIResponse.success(null, "Delete is successful!"));
    }

    @PatchMapping("/me/password")
    public ResponseEntity<APIResponse<Void>> changePassword(@RequestBody ChangePasswordRequest request) {
        service.changePassword(request.newPass(), request.oldPass());
        return ResponseEntity.ok(APIResponse.success(null, "Change password is successful!"));
    }

    @PatchMapping("/me/block")
    public ResponseEntity<APIResponse<Void>> changeBlocked(@RequestBody PasswordRequest request) {
        service.changeBlocked(request.password());
        return ResponseEntity.ok(APIResponse.success(null, "Account is blocked!"));
    }

    @PatchMapping("/me/authenticate")
    public ResponseEntity<APIResponse<Void>> changeAut(@RequestBody PasswordRequest request) {
        service.changeAut(request.password());
        return ResponseEntity.ok(APIResponse.success(null, "Account is authenticated!"));
    }

    @PatchMapping("/me/default-card")
    public ResponseEntity<APIResponse<CardResponse>> changeDefaultCard(@RequestBody ChangeDefaultCardRequest request) {
        CardResponse ans = service.changeDefaultCard(request.numberCard(), request.password());
        return ResponseEntity.ok(APIResponse.success(ans, "Change default card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ad/register")
    public ResponseEntity<APIResponse<AdAccountResponse>> createAccountAd(@RequestBody @Valid AdAccountRequest request) {
        AdAccountResponse ans = service.createAccountAd(request);
        return ResponseEntity.ok(APIResponse.success(ans, "Create account is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad")
    public ResponseEntity<APIResponse<List<AdAccountResponse>>> findAllAccounts() {
        List<AdAccountResponse> ans = service.findAccount();
        return ResponseEntity.ok(APIResponse.success(ans, "Get all accounts is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad/{numberAccount}")
    public ResponseEntity<APIResponse<List<AdAccountResponse>>> findAccountByNumber(@PathVariable String numberAccount) {
        List<AdAccountResponse> ans = service.findAccount(numberAccount);
        return ResponseEntity.ok(APIResponse.success(ans, "Find account is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/ad/{numberAccount}")
    public ResponseEntity<APIResponse<AdAccountResponse>> updateAccountAd(
            @RequestBody @Valid AdAccountUpdateRequest request,
            @PathVariable String numberAccount) {
        AdAccountResponse ans = service.updateAccountAd(request, numberAccount);
        return ResponseEntity.ok(APIResponse.success(ans, "Update account is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/ad/{numberAccount}")
    public ResponseEntity<APIResponse<Void>> deleteAccountAd(@PathVariable String numberAccount) {
        service.deleteAccountAd(numberAccount);
        return ResponseEntity.ok(APIResponse.success(null, "Delete account is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberAccount}/reset-password")
    public ResponseEntity<APIResponse<Void>> resetPassword(
            @RequestBody AdResetPasswordRequest request,
            @PathVariable String numberAccount) {
        service.resetPassword(request.newPass(), numberAccount);
        return ResponseEntity.ok(APIResponse.success(null, "Reset password is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberAccount}/block")
    public ResponseEntity<APIResponse<Void>> changeBlockedAd(@PathVariable String numberAccount) {
        service.changeBlockedAd(numberAccount);
        return ResponseEntity.ok(APIResponse.success(null, "Change blocked status is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberAccount}/authenticate")
    public ResponseEntity<APIResponse<Void>> changeAutAd(@PathVariable String numberAccount) {
        service.changeAutAd(numberAccount);
        return ResponseEntity.ok(APIResponse.success(null, "Change authentication status is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberAccount}/default-card")
    public ResponseEntity<APIResponse<AdCardResponse>> changeDefaultCardAd(
            @RequestBody AdChangeDefaultCardRequest request,
            @PathVariable String numberAccount) {
        AdCardResponse ans = service.changeDefaultCardAd(request.numberCard(), numberAccount);
        return ResponseEntity.ok(APIResponse.success(ans, "Change default card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberAccount}/role")
    public ResponseEntity<APIResponse<Void>> changeRole(
            @RequestBody AdChangeRoleRequest request,
            @PathVariable String numberAccount) {
        service.changeRole(numberAccount, request.role());
        return ResponseEntity.ok(APIResponse.success(null, "Change role is successful!"));
    }
}