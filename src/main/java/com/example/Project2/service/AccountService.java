package com.example.Project2.service;

import com.example.Project2.dto.AdminRequest.AdAccountRequest;
import com.example.Project2.dto.AdminRequest.AdAccountUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdAccountResponse;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.AccountRequest;
import com.example.Project2.dto.UserRequest.AccountUpdateRequest;
import com.example.Project2.dto.UserResponse.AccountResponse;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.enums.ROLES;

import java.util.List;

public interface AccountService {
    AccountResponse createAccount(AccountRequest request);

    AdAccountResponse createAccountAd(AdAccountRequest request);

    boolean deleteAccountAd(String numberAccount);

    boolean deleteAccount(String password);

    AccountResponse updateAccount(AccountUpdateRequest request, String password);

    AdAccountResponse updateAccountAd(AdAccountUpdateRequest request, String numberAccount);

    List<AdAccountResponse> findAccount(String numberAccount);

    List<AdAccountResponse> findAccount();

    boolean changePassword(String newPass, String oldPass);

    boolean resetPassword(String newPass, String numberAccount);

    boolean changeBlocked(String password);

    boolean changeBlockedAd(String numberAccount);

    boolean changeAut(String password);

    boolean changeAutAd(String numberAccount);

    CardResponse changeDefaultCard(String numberCard, String password);

    AdCardResponse changeDefaultCardAd(String numberCard, String numberAccount);

    boolean changeRole(String numberAccount, ROLES role);
}
