package com.example.Project2.service;

import com.example.Project2.dto.UserResponse.HistoryTransactionResponse;
import com.example.Project2.entity.HistoryTransaction;

import java.time.Instant;
import java.util.List;

public interface HistoryTransactionService {
    HistoryTransactionResponse createHis(HistoryTransaction entity);

    List<HistoryTransactionResponse> showHisAd();

    List<HistoryTransactionResponse> findHisAd(String id, String source, String target, Instant start,
                                               Instant end, Double min, Double max, String numberCard,
                                               String numberAccount, String content);

    List<HistoryTransactionResponse> showHis();

    List<HistoryTransactionResponse> findHis(Instant time);


}
