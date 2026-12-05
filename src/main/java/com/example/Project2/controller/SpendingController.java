package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.Spending;
import com.example.Project2.service.SpendingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/spendings")
public class SpendingController {
    private final SpendingService service;

    @GetMapping
    public ResponseEntity<APIResponse<List<SpendingResponse>>> showMySpendings(
            @RequestParam String numberCard) {
        List<SpendingResponse> ans = service.showSpending(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Get spendings is successful!"));
    }

    @GetMapping("/search")
    public ResponseEntity<APIResponse<List<SpendingResponse>>> findMySpendings(
            @RequestParam Instant dateSpending,
            @RequestParam String numberCard) {
        List<SpendingResponse> ans = service.findSpending(dateSpending, numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Find spendings is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ad")
    public ResponseEntity<APIResponse<SpendingResponse>> createSpendingAd(
            @RequestBody Spending entity) {
        SpendingResponse ans = service.createSpending(entity);
        return ResponseEntity.ok(APIResponse.success(ans, "Create spending is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/ad/{id}")
    public ResponseEntity<APIResponse<Void>> deleteSpendingAd(@PathVariable String id) {
        service.deleteSpending(id);
        return ResponseEntity.ok(APIResponse.success(null, "Delete spending is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad")
    public ResponseEntity<APIResponse<List<SpendingResponse>>> showSpendingsAd(
            @RequestParam String numberCard) {
        List<SpendingResponse> ans = service.showSpendingAd(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Get all spendings is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad/search")
    public ResponseEntity<APIResponse<List<SpendingResponse>>> findSpendingsAd(
            @RequestParam Instant dateSpending,
            @RequestParam String numberAccount) {
        List<SpendingResponse> ans = service.findSpendingAd(dateSpending, numberAccount);
        return ResponseEntity.ok(APIResponse.success(ans, "Find spendings is successful!"));
    }
}