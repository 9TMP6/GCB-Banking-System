package com.example.Project2.service;

import com.example.Project2.dto.AdminRequest.AdAccountRequest;
import com.example.Project2.dto.AdminRequest.AdAccountUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdAccountResponse;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.AccountRequest;
import com.example.Project2.dto.UserRequest.AccountUpdateRequest;
import com.example.Project2.dto.UserResponse.AccountResponse;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.entity.Account;
import com.example.Project2.entity.Card;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.enums.ROLES;
import com.example.Project2.exception.MyException;
import com.example.Project2.mapper.AccountMapper;
import com.example.Project2.mapper.CardMapper;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.CardRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AccountServiceImp implements AccountService {
    private final AccountRepository repo;
    private final CardRepository cardRepository;
    private final AccountMapper mapper;
    private final CardMapper cardMapper;
    private final AccountAuth accountAuth;
    private final PasswordEncoder passwordEncoder;


    private boolean isAdmin() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated())
            return false;
        return auth.getAuthorities()
                .stream()
                .anyMatch(it -> it.getAuthority().equals("ROLE_" + ROLES.ADMIN.name()));
    }

    // name = numberAccount
    private String getNumberAccountAuth() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated())
            throw new MyException(APIResponseCode.IS_NULL.getCode(), "Authentication is null!");
        return auth.getName();
    }

    private Account getAccount(String password) {
        Account account = repo.findByNumberAccountAndDeleteAtIsNull(getNumberAccountAuth())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        if (!passwordEncoder.matches(password, account.getPasswordAccount()))
            throw new MyException(APIResponseCode.INVALID_PASSWORD);
        if (account.isBlocked())
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);
        if (!account.isAuthenticated())
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AUTHENTICATED);
        return account;
    }

    private Account getAccountAd(String numberAccount) {
        if (!isAdmin())
            throw new MyException(APIResponseCode.UNAUTHORIZED);
        return repo.findByNumberAccountAndDeleteAtIsNull(numberAccount)
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
    }

    @Override
    public AccountResponse createAccount(AccountRequest request) {
        if (request == null)
            throw new MyException(APIResponseCode.IS_NULL);
        if (repo.existsByNumberAccountAndDeleteAtIsNull(request.numberAccount()))
            throw new MyException(APIResponseCode.ACCOUNT_ALREADY_EXISTS);
        if (repo.existsByEmailAndDeleteAtIsNull(request.email()))
            throw new MyException(APIResponseCode.ACCOUNT_EMAIL_ALREADY_EXISTS);
        Account entity = mapper.toEntity(request);
        entity.setPasswordAccount(passwordEncoder.encode(request.passwordAccount()));
        entity.setCreateAt(Instant.now());
        entity.setDeleteAt(null);
        entity.setBlocked(false);
        entity.setAuthenticated(false);
        entity.setDefaultCard(null);
        entity.setListCard(new ArrayList<>());
        entity.setRole(ROLES.USER);
        return mapper.toDTO(repo.save(entity));
    }

    @Override
    public AdAccountResponse createAccountAd(AdAccountRequest request) {
        if (request == null)
            throw new MyException(APIResponseCode.IS_NULL);
        if (repo.existsByNumberAccountAndDeleteAtIsNull(request.numberAccount()))
            throw new MyException(APIResponseCode.ACCOUNT_ALREADY_EXISTS);
        if (repo.existsByEmailAndDeleteAtIsNull(request.email()))
            throw new MyException(APIResponseCode.ACCOUNT_EMAIL_ALREADY_EXISTS);
        Account entity = mapper.toEntityAd(request);
        entity.setPasswordAccount(passwordEncoder.encode(request.passwordAccount()));
        entity.setCreateAt(Instant.now());
        entity.setDeleteAt(null);
        entity.setBlocked(request.blocked());
        entity.setAuthenticated(request.authenticated());
        entity.setDefaultCard(null);
        entity.setListCard(new ArrayList<>());
        entity.setRole(request.role());
        return mapper.toDTOAd(repo.save(entity));
    }

    @Override
    public AccountResponse updateAccount(AccountUpdateRequest request, String password) {
        Account account = getAccount(password);
        mapper.updateAccount(request, account);
        return mapper.toDTO(repo.save(account));
    }

    @Override
    public boolean deleteAccount(String password) {
        Account account = getAccount(password);
        account.setDeleteAt(Instant.now());
        List<Card> listCard = cardRepository.findAllByDeleteAtIsNullAndAccountNumberAccount(account.getNumberAccount());
        listCard.forEach(it -> {
            it.setDeleteAt(Instant.now());
            cardRepository.save(it);
        });
        account.setDefaultCard(null);
        account.getListCard().clear();
        repo.save(account);
        return true;
    }

    @Override
    public boolean changePassword(String newPass, String oldPass) {
        Account account = getAccount(oldPass);
        account.setPasswordAccount(passwordEncoder.encode(newPass));
        repo.save(account);
        return true;
    }

    @Override
    public boolean changeBlocked(String password) {
        Account account = getAccount(password);
        account.setBlocked(true);
        repo.save(account);
        return true;
    }

    @Override
    public boolean changeAut(String password) {
        Account account = repo.findByNumberAccountAndDeleteAtIsNull(getNumberAccountAuth())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        if (!passwordEncoder.matches(password, account.getPasswordAccount()))
            throw new MyException(APIResponseCode.INVALID_PASSWORD);
        if (account.isBlocked())
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);
        account.setAuthenticated(true);
        repo.save(account);
        return true;
    }

    @Override
    public CardResponse changeDefaultCard(String numberCard, String password) {
        Account account = getAccount(password);
        Card card = cardRepository.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        account.setDefaultCard(card);
        repo.save(account);
        return cardMapper.toDTO(card);
    }

    @Override
    public List<AdAccountResponse> findAccount(String numberAccount) {
        return repo.findAllByNumberAccount(numberAccount)
                .stream().map(mapper::toDTOAd)
                .toList();
    }

    @Override
    public List<AdAccountResponse> findAccount() {
        return repo.findAll().stream().map(mapper::toDTOAd).toList();
    }

    @Override
    public AdAccountResponse updateAccountAd(AdAccountUpdateRequest request, String numberAccount) {
        Account account = getAccountAd(numberAccount);
        mapper.updateAccountAd(request, account);
        return mapper.toDTOAd(repo.save(account));
    }

    @Override
    public boolean deleteAccountAd(String numberAccount) {
        Account account = getAccountAd(numberAccount);
        account.setDeleteAt(Instant.now());
        List<Card> listCard = cardRepository.findAllByDeleteAtIsNullAndAccountNumberAccount(numberAccount);
        listCard.forEach(it -> {
            it.setDeleteAt(Instant.now());
            cardRepository.save(it);
        });
        account.getListCard().clear();
        account.setDefaultCard(null);
        repo.save(account);
        return true;
    }

    @Override
    public boolean resetPassword(String newPass, String numberAccount) {
        Account account = getAccountAd(numberAccount);
        account.setPasswordAccount(passwordEncoder.encode(newPass));
        repo.save(account);
        return true;
    }

    @Override
    public boolean changeBlockedAd(String numberAccount) {
        Account account = getAccountAd(numberAccount);
        account.setBlocked(!account.isBlocked());
        repo.save(account);
        return true;
    }

    @Override
    public boolean changeAutAd(String numberAccount) {
        Account account = getAccountAd(numberAccount);
        account.setAuthenticated(!account.isAuthenticated());
        repo.save(account);
        return true;
    }

    @Override
    public AdCardResponse changeDefaultCardAd(String numberCard, String numberAccount) {
        Account account = getAccountAd(numberAccount);
        Card card = cardRepository.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        account.setDefaultCard(card);
        repo.save(account);
        return cardMapper.toDTOAd(card);
    }

    @Override
    public boolean changeRole(String numberAccount, ROLES role) {
        Account account = getAccountAd(numberAccount);
        account.setRole(role);
        repo.save(account);
        return true;
    }
}