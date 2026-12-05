package com.example.Project2.service;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.example.Project2.dto.AdminRequest.AdCardUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.CardRequest;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.entity.Account;
import com.example.Project2.entity.Card;
import com.example.Project2.entity.CreditCard;
import com.example.Project2.entity.DebitCard;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.enums.GRADECARD;
import com.example.Project2.enums.TYPECARD;
import com.example.Project2.exception.MyException;
import com.example.Project2.mapper.CardMapper;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.CardRepository;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
@Transactional
public class CardServiceImp implements CardService {
    private final CardMapper mapper;
    private final CardRepository repo;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountAuth accountAuth;

    private static final double maxLimitTrans = 3000000;
    private static final double minLimitTrans = 50000;
    private static final int effectivenessTimeYear = 5;
    private static final double feeTrans = 3000;
    private static final double minLimitBalance = 50000;
    private static final double debtLimit = 20000000;
    private static final int termDays = 45;
    private static final double feeDebtForYear = 21;

    private String getNumberAccount() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated())
            throw new MyException(APIResponseCode.IS_NULL.getCode(), "Authentication is null!");
        return auth.getName();
    }

    private Account getAccountAuth(String password) {
        Account account = accountRepository.findByNumberAccountAndDeleteAtIsNull(getNumberAccount())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        if (password == null || !passwordEncoder.matches(password, account.getPasswordAccount()))
            throw new MyException(APIResponseCode.INVALID_PASSWORD);
        if (account.isBlocked())
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);
        if (!account.isAuthenticated())
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AUTHENTICATED);
        return account;
    }

    private Account getAccountAuthAd(String numberAccount) {
        return accountRepository.findByNumberAccountAndDeleteAtIsNull(numberAccount)
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
    }

    private Card createCard(CardRequest request, Account account) {
        if (request == null)
            throw new MyException(APIResponseCode.IS_NULL.getCode(), "Card requets is null!");
        if (repo.existsByNumberCardAndDeleteAtIsNull(request.numberCard()))
            throw new MyException(APIResponseCode.CARD_NUMBER_ALREADY_EXISTS);

        if (!account.checkAvailableAccount())
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AVAILABLE);

        Card card;
        if (TYPECARD.DEBIT.equals(request.typeCard())) {
            DebitCard debitCard = mapper.toDebit(request);
            debitCard.setMinLimitBalance(minLimitBalance);
            card = debitCard;
        } else {
            CreditCard creditCard = mapper.toCredit(request);
            creditCard.setDebt(0);
            creditCard.setTerm(termDays);
            creditCard.setSpending(new ArrayList<>());
            creditCard.setDebtLimit(debtLimit);
            creditCard.setFeeDebtForYear(feeDebtForYear);
            card = creditCard;
        }

        card.setGradeCard(GRADECARD.BASIC);
        card.setBalance(0);
        card.setPIN(passwordEncoder.encode(request.PIN()));
        card.setMaxLimitTrans(maxLimitTrans);
        card.setMinLimitTrans(minLimitTrans);
        card.setCreateAt(Instant.now());
        card.setDeleteAt(null);
        card.setBlocked(false);
        card.setEffectivenessTime(effectivenessTimeYear);
        card.setFeeTrans(feeTrans);
        account.addCard(card);

        accountRepository.save(account);
        repo.save(card);
        return card;
    }

    private void deleteCard(String numberCard, Account account) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.ACCOUNT_NOT_FOUND);
        account.deleteCard(card);
        repo.save(card);
        accountRepository.save(account);
    }

    @Override
    public CardResponse createCard(CardRequest request, String password) {
        Account account = getAccountAuth(password);
        Card card = createCard(request, account);
        return mapper.toDTO(card);
    }

    @Override
    public AdCardResponse createCardAd(CardRequest request, String numberAccount) {
        Account account = getAccountAuthAd(numberAccount);
        Card card = createCard(request, account);
        return mapper.toDTOAd(card);
    }

    @Override
    public boolean deleteCard(String numberCard, String password) {
        Account account = getAccountAuth(password);
        deleteCard(numberCard, account);
        return true;
    }

    @Override
    public boolean deleteCard(String numberCard) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        Account account = card.getAccount();
        deleteCard(numberCard, account);
        return true;
    }

    @Override
    public AdCardResponse updateCard(AdCardUpdateRequest request) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(request.numberCard())
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        mapper.updateCardAd(request, card);
        return mapper.toDTOAd(repo.save(card));
    }

    @Override
    public CardResponse findCard(String numberCard) {
        String numberAccount = getNumberAccount();
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().getNumberAccount().equals(numberAccount))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        return mapper.toDTO(card);
    }

    @Override
    public List<CardResponse> findCard() {
        String numberAccount = getNumberAccount();
        List<Card> listCard = repo.findAllByDeleteAtIsNullAndAccountNumberAccount(numberAccount);
        return listCard.stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<AdCardResponse> findCardAd(String numberCard) {
        return repo.findAllByNumberCard(numberCard).stream()
                .map(mapper::toDTOAd).toList();
    }

    @Override
    public List<AdCardResponse> findCardAd() {
        return repo.findAll().stream().map(mapper::toDTOAd).toList();
    }

    @Override
    public CardResponse upGradeCard(String numberCard) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        switch (card.getGradeCard()) {
            case BASIC -> card.setGradeCard(GRADECARD.SILVER);
            case SILVER -> card.setGradeCard(GRADECARD.GOLD);
            case GOLD -> card.setGradeCard(GRADECARD.DIAMOND);
            case DIAMOND -> throw new MyException(APIResponseCode.CARD_OVER_GRADE);
        }
        return mapper.toDTO(repo.save(card));
    }

    @Override
    public boolean changePIN(String PIN, String numberCard, String passwordAccount) {
        Account account = getAccountAuth(passwordAccount);
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        card.setPIN(passwordEncoder.encode(PIN));
        repo.save(card);
        return true;
    }

    @Override
    public boolean changePINAd(String PIN, String numberCard) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        card.setPIN(passwordEncoder.encode(PIN));
        repo.save(card);
        return true;
    }

    @Override
    public boolean changeBlocked(String password, String numberCard) {
        Account account = getAccountAuth(password);
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        card.setBlocked(true);
        repo.save(card);
        return true;
    }

    @Override
    public boolean changeBlockedAd(String numberCard) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        card.setBlocked(!card.isBlocked());
        repo.save(card);
        return true;
    }

}
