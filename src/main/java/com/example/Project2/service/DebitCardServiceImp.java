package com.example.Project2.service;

import com.example.Project2.entity.*;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.CardRepository;
import com.example.Project2.repository.HistoryTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class DebitCardServiceImp implements DebitCardService {
    private final CardRepository repo;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccountAuth accountAuth;
    private final HistoryTransactionRepository historyTransactionRepository;

    private Account getAccount() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated())
            throw new MyException(APIResponseCode.IS_NULL);
        Account account = accountRepository.findByNumberAccountAndDeleteAtIsNull(auth.getName())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
        if (account.isBlocked())
            throw new MyException(APIResponseCode.ACCOUNT_BLOCKED);
        if (!account.isAuthenticated())
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AUTHENTICATED);
        return account;
    }

    private boolean checkLimit(double amount, DebitCard debitCard) {
        if (amount <= 0 || amount < debitCard.getMinLimitTrans())
            throw new MyException(APIResponseCode.BELOW_MINLIMIT);
        if (amount > debitCard.getMaxLimitTrans())
            throw new MyException(APIResponseCode.EXTREME_MAXLIMIT);
        return true;
    }

    private boolean amountIsAvailable(double amount, DebitCard debitCard) {
        checkLimit(amount, debitCard);
        if (debitCard.getBalance() < amount)
            throw new MyException(APIResponseCode.OVER_BALANCE);
        return true;
    }

    private boolean checkCard(Card card, Account account, String PIN) {
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        if (!passwordEncoder.matches(PIN, card.getPIN()))
            throw new MyException(APIResponseCode.INVALID_PIN);
        return true;
    }

    @Override
    public HistoryTransaction sendMoney(double amount, String numberAccountTarget, String numberCard, String PIN, String content) {
        Account account = getAccount();
        Card rawCard = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!(rawCard instanceof DebitCard debitCard))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        if (!debitCard.availabeCard())
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE);
        checkCard(debitCard, account, PIN);
        amountIsAvailable(amount, debitCard);

        double totalDeduct = amount + debitCard.getFeeTrans();
        if (debitCard.getBalance() < totalDeduct)
            throw new MyException(APIResponseCode.OVER_BALANCE);
        if (debitCard.getBalance() - totalDeduct < debitCard.getMinLimitBalance())
            throw new MyException(APIResponseCode.BELOW_MINBALANCE);
        Account accountTarget = accountRepository.findByNumberAccountAndDeleteAtIsNull(numberAccountTarget)
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND.getCode(), "Target Account is not found!"));
        if (accountTarget.equals(account))
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AVAILABLE.getCode(), "Cannot transfer money to yourself!");
        if (!accountTarget.checkAvailableAccount())
            throw new MyException(APIResponseCode.ACCOUNT_NOT_AVAILABLE.getCode(), "Target Account is not available!");
        Card targetCard = accountTarget.getDefaultCard();
        if (targetCard == null || !targetCard.availabeCard())
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE.getCode(), "Target Account has no active default card!");
        debitCard.withdraw(totalDeduct);
        targetCard.deposit(amount);
        repo.save(debitCard);
        repo.save(targetCard);
        HistoryTransaction history = HistoryTransaction.create(
                debitCard, account, numberCard, numberAccountTarget, amount, content
        );
        return historyTransactionRepository.save(history);
    }

    @Override
    public HistoryTransaction deposit(double amount, String numberCard, String PIN, String content) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (card instanceof CreditCard) throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        DebitCard debitCard = (DebitCard) card;
        Account account = getAccount();
        if (!debitCard.availabeCard())
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE);
        if (checkCard(debitCard, account, PIN) && checkLimit(amount, debitCard)) {
            debitCard.deposit(amount);
            repo.save(debitCard);
            HistoryTransaction his = HistoryTransaction.create(debitCard, account, "ATM", numberCard, amount, content);
            return historyTransactionRepository.save(his);
        }
        return null;
    }

    @Override
    public HistoryTransaction withdraw(double amount, String numberCard, String PIN, String content) {
        Card card = repo.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (card instanceof CreditCard) throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        DebitCard debitCard = (DebitCard) card;
        Account account = getAccount();
        if (!debitCard.availabeCard())
            throw new MyException(APIResponseCode.CARD_NOT_AVAILABLE);
        if (debitCard.getBalance() - amount < debitCard.getMinLimitBalance())
            throw new MyException(APIResponseCode.BELOW_MINBALANCE);
        if (checkCard(debitCard, account, PIN) && amountIsAvailable(amount, debitCard)) {
            debitCard.withdraw(amount);
            repo.save(debitCard);
            HistoryTransaction his = HistoryTransaction.create(debitCard, account, numberCard, "ATM", amount, content);
            return historyTransactionRepository.save(his);
        }
        return null;
    }
}
