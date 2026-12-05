package com.example.Project2.service;

import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.Account;
import com.example.Project2.entity.Card;
import com.example.Project2.entity.Spending;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.mapper.SpendingMapper;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.CardRepository;
import com.example.Project2.repository.SpendingRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class SpendingServiceImp implements SpendingService {
    private final SpendingRepository repo;
    private final AccountAuth accountAuth;
    private final SpendingMapper mapper;
    private final AccountRepository accountRepository;
    private final CardRepository cardRepository;

    private Account getAccount() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated())
            throw new MyException(APIResponseCode.IS_NULL);
        return accountRepository.findByNumberAccountAndDeleteAtIsNull(auth.getName())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
    }

    @Override
    public SpendingResponse createSpending(Spending entity) {
        if (entity.getDateSpending() == null) {
            entity.setDateSpending(Instant.now());
        }
        return mapper.toDTO(repo.save(entity));
    }

    @Override
    public boolean deleteSpending(String id) {
        Spending spending = repo.findByIdAndDeleteAtIsNull(id)
                .orElseThrow(() -> new MyException(APIResponseCode.SPENDING_NOT_FOUND));
        spending.deleteSpending();
        return true;
    }

    @Override
    public List<SpendingResponse> showSpending(String numberCard) {
        Account account = getAccount();
        Card card = cardRepository.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        return repo.findAllByCreditCardNumberCardAndDeleteAtIsNull(numberCard)
                .stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<SpendingResponse> showSpendingAd(String numberCard) {
        return repo.findAllByCreditCardNumberCard(numberCard)
                .stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<SpendingResponse> findSpending(Instant dateSpending, String numberCard) {
        Account account = getAccount();
        Card card = cardRepository.findByNumberCardAndDeleteAtIsNull(numberCard)
                .orElseThrow(() -> new MyException(APIResponseCode.CARD_NOT_FOUND));
        if (!card.getAccount().equals(account))
            throw new MyException(APIResponseCode.CARD_NOT_FOUND);
        return repo.findAllByDateSpendingAndCreditCardNumberCardAndDeleteAtIsNull(dateSpending, numberCard)
                .stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<SpendingResponse> findSpendingAd(Instant dateSpending, String numberAccount) {
        return repo.findAllByDateSpendingAndCreditCardAccountNumberAccountAndDeleteAtIsNull(dateSpending, numberAccount)
                .stream().map(mapper::toDTO).toList();
    }
}