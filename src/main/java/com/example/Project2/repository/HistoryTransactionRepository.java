package com.example.Project2.repository;

import com.example.Project2.entity.HistoryTransaction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import java.time.Instant;
import java.util.List;

public interface HistoryTransactionRepository extends JpaRepository<HistoryTransaction, String>, JpaSpecificationExecutor<HistoryTransaction> {
    List<HistoryTransaction> findAllByOrderByTimeDesc();

    List<HistoryTransaction> findAllByAccountNumberAccount(String numberAccount);

    List<HistoryTransaction> findAllByAccountNumberAccountAndTime(String numberAccount, Instant time);
}
