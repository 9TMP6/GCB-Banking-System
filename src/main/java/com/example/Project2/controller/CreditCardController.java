package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.UserRequest.CardTransactionRequest;
import com.example.Project2.dto.UserRequest.CardTransferRequest;
import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.HistoryTransaction;
import com.example.Project2.service.CreditCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/credit-cards")
public class CreditCardController {
    private final CreditCardService service;

    @PostMapping("/transfer")
    public ResponseEntity<APIResponse<HistoryTransaction>> sendMoney(@RequestBody CardTransferRequest request) {
        HistoryTransaction ans = service.sendMoney(
                request.amount(),
                request.numberAccountTarget(),
                request.numberCard(),
                request.pin(),
                request.content()
        );
        return ResponseEntity.ok(APIResponse.success(ans, "Transfer money is successful!"));
    }

    @PostMapping("/deposit")
    public ResponseEntity<APIResponse<HistoryTransaction>> deposit(@RequestBody CardTransactionRequest request) {
        HistoryTransaction ans = service.deposit(
                request.amount(),
                request.numberCard(),
                request.pin(),
                request.content()
        );
        return ResponseEntity.ok(APIResponse.success(ans, "Pay credit debt is successful!"));
    }

    @PostMapping("/withdraw")
    public ResponseEntity<APIResponse<HistoryTransaction>> withdraw(@RequestBody CardTransactionRequest request) {
        HistoryTransaction ans = service.withdraw(
                request.amount(),
                request.numberCard(),
                request.pin(),
                request.content()
        );
        return ResponseEntity.ok(APIResponse.success(ans, "Withdraw is successful!"));
    }

    @GetMapping("/{numberCard}/spendings")
    public ResponseEntity<APIResponse<List<SpendingResponse>>> showSpending(@PathVariable String numberCard) {
        List<SpendingResponse> ans = service.showSpending(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Get spendings is successful!"));
    }

    @GetMapping("/{numberCard}/spendings/search")
    public ResponseEntity<APIResponse<List<SpendingResponse>>> findSpending(
            @PathVariable String numberCard,
            @RequestParam Instant dateSpending) {
        List<SpendingResponse> ans = service.findSpending(dateSpending, numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Find spending is successful!"));
    }

    @GetMapping("/{numberCard}/debt")
    public ResponseEntity<APIResponse<Double>> sumDebt(@PathVariable String numberCard) {
        double ans = service.sumDebt(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Get debt is successful!"));
    }
}