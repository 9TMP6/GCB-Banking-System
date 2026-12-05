package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.UserResponse.HistoryTransactionResponse;
import com.example.Project2.entity.HistoryTransaction;
import com.example.Project2.service.HistoryTransactionService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/transactions")
public class HistoryTransactionController {
    private final HistoryTransactionService service;

    @GetMapping
    public ResponseEntity<APIResponse<List<HistoryTransactionResponse>>> showMyHistory() {
        List<HistoryTransactionResponse> ans = service.showHis();
        return ResponseEntity.ok(APIResponse.success(ans, "Get transaction history is successful!"));
    }

    @GetMapping("/search")
    public ResponseEntity<APIResponse<List<HistoryTransactionResponse>>> findMyHistory(
            @RequestParam Instant time) {
        List<HistoryTransactionResponse> ans = service.findHis(time);
        return ResponseEntity.ok(APIResponse.success(ans, "Find transaction history is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ad")
    public ResponseEntity<APIResponse<HistoryTransactionResponse>> createHistoryAd(
            @RequestBody HistoryTransaction entity) {
        HistoryTransactionResponse ans = service.createHis(entity);
        return ResponseEntity.ok(APIResponse.success(ans, "Create transaction history is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad")
    public ResponseEntity<APIResponse<List<HistoryTransactionResponse>>> showAllHistoryAd() {
        List<HistoryTransactionResponse> ans = service.showHisAd();
        return ResponseEntity.ok(APIResponse.success(ans, "Get all transaction history is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad/search")
    public ResponseEntity<APIResponse<List<HistoryTransactionResponse>>> findHistoryAd(
            @RequestParam(required = false) String id,
            @RequestParam(required = false) String source,
            @RequestParam(required = false) String target,
            @RequestParam(required = false) Instant start,
            @RequestParam(required = false) Instant end,
            @RequestParam(required = false) Double min,
            @RequestParam(required = false) Double max,
            @RequestParam(required = false) String numberCard,
            @RequestParam(required = false) String numberAccount,
            @RequestParam(required = false) String content) {
        List<HistoryTransactionResponse> ans = service.findHisAd(
                id, source, target, start, end, min, max, numberCard, numberAccount, content
        );
        return ResponseEntity.ok(APIResponse.success(ans, "Search transaction history is successful!"));
    }
}