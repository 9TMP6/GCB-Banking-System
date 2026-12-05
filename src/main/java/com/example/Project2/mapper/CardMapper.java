package com.example.Project2.mapper;

import com.example.Project2.dto.AdminRequest.AdCardUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdCardResponse;
import com.example.Project2.dto.UserRequest.CardRequest;
import com.example.Project2.dto.UserResponse.CardResponse;
import com.example.Project2.entity.Card;
import com.example.Project2.entity.CreditCard;
import com.example.Project2.entity.DebitCard;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface CardMapper {

    CardResponse toDTO(Card entity);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gradeCard", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "maxLimitTrans", ignore = true)
    @Mapping(target = "minLimitTrans", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "deleteAt", ignore = true)
    @Mapping(target = "blocked", ignore = true)
    @Mapping(target = "effectivenessTime", ignore = true)
    @Mapping(target = "feeTrans", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "minLimitBalance", ignore = true)
    DebitCard toDebit(CardRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "gradeCard", ignore = true)
    @Mapping(target = "balance", ignore = true)
    @Mapping(target = "maxLimitTrans", ignore = true)
    @Mapping(target = "minLimitTrans", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "deleteAt", ignore = true)
    @Mapping(target = "blocked", ignore = true)
    @Mapping(target = "effectivenessTime", ignore = true)
    @Mapping(target = "feeTrans", ignore = true)
    @Mapping(target = "account", ignore = true)
    @Mapping(target = "debt", ignore = true)
    @Mapping(target = "debtLimit", ignore = true)
    @Mapping(target = "term", ignore = true)
    @Mapping(target = "feeDebtForYear", ignore = true)
    @Mapping(target = "spending", ignore = true)
    CreditCard toCredit(CardRequest request);

    @Mapping(source = "account.nameOwner", target = "nameOwner")
    AdCardResponse toDTOAd(Card entity);

    void updateCardAd(AdCardUpdateRequest request, @MappingTarget Card entity);
}
