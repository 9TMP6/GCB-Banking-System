package com.example.Project2.service;

import java.util.List;

import com.example.Project2.dto.AdminRequest.AdCardUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.CardRequest;
import com.example.Project2.dto.UserResponse.CardResponse;

public interface CardService {
    CardResponse createCard(CardRequest request, String password);

    AdCardResponse createCardAd(CardRequest request, String numberAccount);

    boolean deleteCard(String numberCard, String password);

    boolean deleteCard(String numberCard);

    AdCardResponse updateCard(AdCardUpdateRequest request);

    CardResponse findCard(String numberCard);

    List<AdCardResponse> findCardAd(String numberCard);

    List<CardResponse> findCard();

    List<AdCardResponse> findCardAd();

    CardResponse upGradeCard(String numberCard);

    boolean changePIN(String PIN, String numberCard, String passwordAccount);

    boolean changePINAd(String PIN, String numberCard);

    boolean changeBlocked(String password, String numberCard);

    boolean changeBlockedAd(String numberCard);

}
