package com.example.Project2.service;

import com.example.Project2.config.MySpecification;
import com.example.Project2.dto.UserResponse.HistoryTransactionResponse;
import com.example.Project2.entity.Account;
import com.example.Project2.entity.HistoryTransaction;
import com.example.Project2.enums.APIResponseCode;
import com.example.Project2.exception.MyException;
import com.example.Project2.mapper.HistoryTransactionMapper;
import com.example.Project2.repository.AccountRepository;
import com.example.Project2.repository.HistoryTransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;

@Transactional
@RequiredArgsConstructor
@Service
public class HistoryTransactionServiceImp implements HistoryTransactionService {
    private final HistoryTransactionMapper mapper;
    private final HistoryTransactionRepository repo;
    private final AccountAuth accountAuth;
    private final AccountRepository accountRepository;

    private Account getAccount() {
        Authentication auth = accountAuth.getAuth();
        if (auth == null || !auth.isAuthenticated()) throw new MyException(APIResponseCode.IS_NULL);
        return accountRepository.findByNumberAccountAndDeleteAtIsNull(auth.getName())
                .orElseThrow(() -> new MyException(APIResponseCode.ACCOUNT_NOT_FOUND));
    }

    @Override
    public HistoryTransactionResponse createHis(HistoryTransaction entity) {
        if (entity.getTime() == null) {
            entity.setTime(Instant.now());
        }
        if (entity.getContent() == null || entity.getContent().isBlank()) {
            entity.setContent("Giao dịch quản trị GCB");
        }
        return mapper.toDTO(repo.save(entity));
    }

    @Override
    public List<HistoryTransactionResponse> showHisAd() {
        return repo.findAllByOrderByTimeDesc().stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<HistoryTransactionResponse> findHisAd(String id, String source, String target,
                                                      Instant start, Instant end, Double min, Double max,
                                                      String numberCard, String numberAccount, String content) {
        Specification<HistoryTransaction> ans = Specification
                .where(MySpecification.filterById(id))
                .and(MySpecification.filterBySource(source))
                .and(MySpecification.filterByTarget(target))
                .and(MySpecification.filterByContent(content))
                .and(MySpecification.filterByAmount(min, max))
                .and(MySpecification.filterByTime(start, end))
                .and(MySpecification.filterByNumberAccount(numberAccount))
                .and(MySpecification.filterByNumberCard(numberCard));
        return repo.findAll(ans).stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<HistoryTransactionResponse> showHis() {
        Account account = getAccount();
        return repo.findAllByAccountNumberAccount(account.getNumberAccount())
                .stream().map(mapper::toDTO).toList();
    }

    @Override
    public List<HistoryTransactionResponse> findHis(Instant time) {
        Account account = getAccount();
        return repo.findAllByAccountNumberAccountAndTime(account.getNumberAccount(), time)
                .stream().map(mapper::toDTO).toList();
    }
}
