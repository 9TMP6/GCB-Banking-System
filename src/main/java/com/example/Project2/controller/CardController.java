package com.example.Project2.controller;

import com.example.Project2.config.APIResponse;
import com.example.Project2.dto.AdminRequest.AdCardUpdateRequest;
import com.example.Project2.dto.AdminRequest.AdChangePinRequest;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.CardRequest;
import com.example.Project2.dto.UserRequest.ChangePinRequest;
import com.example.Project2.dto.UserRequest.PasswordRequest;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.service.CardService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/cards")
public class CardController {
    private final CardService service;

    @PostMapping
    public ResponseEntity<APIResponse<CardResponse>> createCard(
            @RequestBody @Valid CardRequest request,
            @RequestParam String password) {
        CardResponse ans = service.createCard(request, password);
        return ResponseEntity.ok(APIResponse.success(ans, "Create card is successful!"));
    }

    @GetMapping
    public ResponseEntity<APIResponse<List<CardResponse>>> findAllMyCards() {
        List<CardResponse> ans = service.findCard();
        return ResponseEntity.ok(APIResponse.success(ans, "Get all cards is successful!"));
    }

    @GetMapping("/{numberCard}")
    public ResponseEntity<APIResponse<CardResponse>> findMyCard(@PathVariable String numberCard) {
        CardResponse ans = service.findCard(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Find card is successful!"));
    }

    @DeleteMapping("/{numberCard}")
    public ResponseEntity<APIResponse<Void>> deleteCard(
            @PathVariable String numberCard,
            @RequestBody PasswordRequest request) {
        service.deleteCard(numberCard, request.password());
        return ResponseEntity.ok(APIResponse.success(null, "Delete card is successful!"));
    }

    @PatchMapping("/{numberCard}/pin")
    public ResponseEntity<APIResponse<Void>> changePIN(
            @PathVariable String numberCard,
            @RequestBody ChangePinRequest request) {
        service.changePIN(request.pin(), numberCard, request.password());
        return ResponseEntity.ok(APIResponse.success(null, "Change PIN is successful!"));
    }

    @PatchMapping("/{numberCard}/block")
    public ResponseEntity<APIResponse<Void>> changeBlocked(
            @PathVariable String numberCard,
            @RequestBody PasswordRequest request) {
        service.changeBlocked(request.password(), numberCard);
        return ResponseEntity.ok(APIResponse.success(null, "Card is blocked!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping("/ad/{numberAccount}")
    public ResponseEntity<APIResponse<AdCardResponse>> createCardAd(
            @RequestBody @Valid CardRequest request,
            @PathVariable String numberAccount) {
        AdCardResponse ans = service.createCardAd(request, numberAccount);
        return ResponseEntity.ok(APIResponse.success(ans, "Create card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad")
    public ResponseEntity<APIResponse<List<AdCardResponse>>> findAllCardsAd() {
        List<AdCardResponse> ans = service.findCardAd();
        return ResponseEntity.ok(APIResponse.success(ans, "Get all cards is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/ad/{numberCard}")
    public ResponseEntity<APIResponse<List<AdCardResponse>>> findCardAd(@PathVariable String numberCard) {
        List<AdCardResponse> ans = service.findCardAd(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Find card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/ad")
    public ResponseEntity<APIResponse<AdCardResponse>> updateCardAd(@RequestBody @Valid AdCardUpdateRequest request) {
        AdCardResponse ans = service.updateCard(request);
        return ResponseEntity.ok(APIResponse.success(ans, "Update card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/ad/{numberCard}")
    public ResponseEntity<APIResponse<Void>> deleteCardAd(@PathVariable String numberCard) {
        service.deleteCard(numberCard);
        return ResponseEntity.ok(APIResponse.success(null, "Delete card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberCard}/upgrade")
    public ResponseEntity<APIResponse<CardResponse>> upGradeCard(@PathVariable String numberCard) {
        CardResponse ans = service.upGradeCard(numberCard);
        return ResponseEntity.ok(APIResponse.success(ans, "Upgrade card is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberCard}/pin")
    public ResponseEntity<APIResponse<Void>> changePINAd(
            @PathVariable String numberCard,
            @RequestBody AdChangePinRequest request) {
        service.changePINAd(request.pin(), numberCard);
        return ResponseEntity.ok(APIResponse.success(null, "Change PIN is successful!"));
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PatchMapping("/ad/{numberCard}/block")
    public ResponseEntity<APIResponse<Void>> changeBlockedAd(@PathVariable String numberCard) {
        service.changeBlockedAd(numberCard);
        return ResponseEntity.ok(APIResponse.success(null, "Change blocked status is successful!"));
    }
}