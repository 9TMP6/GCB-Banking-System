package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.UserRequest.CardTransactionRequest;
import com.example.Project2.dto.UserRequest.CardTransferRequest;
import com.example.Project2.entity.HistoryTransaction;
import com.example.Project2.service.DebitCardService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/debit-cards")
public class DebitCardController {
    private final DebitCardService service;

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
        return ResponseEntity.ok(APIResponse.success(ans, "Deposit is successful!"));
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
}