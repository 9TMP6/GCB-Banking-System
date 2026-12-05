package com.example.Project2.service;

import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.*;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.mapper.SpendingMapper;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.CardRepository;
import com.example.Project2.repository.HistoryTransactionRepository;
import com.example.Project2.repository.SpendingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@Transactional
@RequiredArgsConstructor
public class CreditCardServiceImp implements CreditCardService {
    private final CardRepository repo;
    private final AccountRepository accountRepository;
    private final SpendingRepository spendingRepository;
    private final HistoryTransactionRepository historyTransactionRepository;
    private final SpendingMapper spendingMapper;
    private final PasswordEncoder passwordEncoder;
    private final AccountAuth accountAuth;

    private Account getAccount() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated()) {
            throw new MyException(APIResponseCode.IS_NULL);
        }
        Account account = accountRepository.findByNumberAccountAndDeleteAtIsNull(auth.getName())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        if (account.isBlocked()) {
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);
        }
        if (!account.isAuthenticated()) {
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AUTHENTICATED);
        }
        return account;
    }

    private CreditCard getValidCreditCard(String numberCard, Account account, String PIN) {
        Card rawCard = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!(rawCard instanceof CreditCard creditCard)) {
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        }
        if (!creditCard.getAccount().equals(account)) {
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        }
        if (!creditCard.availabeCard()) {
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE);
        }
        if (PIN != null && !passwordEncoder.matches(PIN, creditCard.getPIN())) {
            throw new MyException(APIResponseCode.INVALID_PIN);
        }
        return creditCard;
    }

    private void checkTransactionLimit(double amount, CreditCard creditCard) {
        if (amount <= 0 || amount < creditCard.getMinLimitTrans()) {
            throw new MyException(APIResponseCode.BELOW_MINLIMIT);
        }
        if (amount > creditCard.getMaxLimitTrans()) {
            throw new MyException(APIResponseCode.EXTREME_MAXLIMIT);
        }
    }

    @Override
    public HistoryTransaction sendMoney(double amount, String numberAccountTarget, String numberCard, String PIN, String content) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, PIN);
        checkTransactionLimit(amount, creditCard);

        double totalCharge = amount + creditCard.getFeeTrans();
        if (creditCard.getDebt() + totalCharge > creditCard.getDebtLimit()) {
            throw new MyException(APIResponseCode.OVER_BALANCE);
        }

        Account accountTarget = accountRepository.findByNumberAccountAndDeleteAtIsNull(numberAccountTarget)
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND.getCode(), "Target Account is not found!"));
        if (accountTarget.equals(account)) {
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AVAILABLE.getCode(), "Cannot transfer money to yourself!");
        }
        if (!accountTarget.checkAvailableAccount()) {
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AVAILABLE.getCode(), "Target Account is not available!");
        }
        Card targetCard = accountTarget.getDefaultCard();
        if (targetCard == null || !targetCard.availabeCard()) {
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE.getCode(), "Target Account has no active default card!");
        }

        creditCard.addDebt(totalCharge);
        targetCard.deposit(amount);
        repo.save(creditCard);
        repo.save(targetCard);

        Spending spending = Spending.create(creditCard, totalCharge, Instant.now());
        spendingRepository.save(spending);

        HistoryTransaction history = HistoryTransaction.create(
                creditCard, account, numberCard, numberAccountTarget, amount, content
        );
        return historyTransactionRepository.save(history);
    }

    @Override
    public HistoryTransaction deposit(double amount, String numberCard, String PIN, String content) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, PIN);
        if (amount <= 0) {
            throw new MyException(APIResponseCode.BELOW_MINLIMIT);
        }

        double actualPay = Math.min(amount, creditCard.getDebt());
        creditCard.payDebt(actualPay);
        repo.save(creditCard);

        String note = (content == null || content.isBlank()) ? "Thanh toán dư nợ thẻ tín dụng" : content;
        HistoryTransaction history = HistoryTransaction.create(
                creditCard, account, "PAYMENT", numberCard, actualPay, note
        );
        return historyTransactionRepository.save(history);
    }

    @Override
    public HistoryTransaction withdraw(double amount, String numberCard, String PIN, String content) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, PIN);
        checkTransactionLimit(amount, creditCard);

        double totalCharge = amount + creditCard.getFeeTrans();
        if (creditCard.getDebt() + totalCharge > creditCard.getDebtLimit()) {
            throw new MyException(APIResponseCode.OVER_BALANCE);
        }

        creditCard.addDebt(totalCharge);
        repo.save(creditCard);

        Spending spending = Spending.create(creditCard, totalCharge, Instant.now());
        spendingRepository.save(spending);

        String note = (content == null || content.isBlank()) ? "Rút tiền mặt thẻ tín dụng" : content;
        HistoryTransaction history = HistoryTransaction.create(
                creditCard, account, numberCard, "ATM", amount, note
        );
        return historyTransactionRepository.save(history);
    }

    @Override
    public List<SpendingResponse> showSpending(String numberCard) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, null);
        return spendingRepository.findAllByCreditCardNumberCardAndDeleteAtIsNull(creditCard.getNumberCard())
                .stream()
                .map(spendingMapper::toDTO)
                .toList();
    }

    @Override
    public List<SpendingResponse> findSpending(Instant dateSpending, String numberCard) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, null);
        return spendingRepository
                .findAllByDateSpendingAndCreditCardNumberCardAndDeleteAtIsNull(dateSpending, creditCard.getNumberCard())
                .stream()
                .map(spendingMapper::toDTO)
                .toList();
    }

    @Override
    public double sumDebt(String numberCard) {
        Account account = getAccount();
        CreditCard creditCard = getValidCreditCard(numberCard, account, null);
        return creditCard.getDebt();
    }
}