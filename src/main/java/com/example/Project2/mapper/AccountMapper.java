package com.example.Project2.mapper;

import com.example.Project2.dto.AdminRequest.AdAccountRequest;
import com.example.Project2.dto.AdminRequest.AdAccountUpdateRequest;
import com.example.Project2.dto.AdminResponse.AdAccountResponse;
import com.example.Project2.dto.UserRequest.AccountRequest;
import com.example.Project2.dto.UserRequest.AccountUpdateRequest;
import com.example.Project2.dto.UserResponse.AccountResponse;
import com.example.Project2.entity.Account;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;

@Mapper(componentModel = "spring")
public interface AccountMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "deleteAt", ignore = true)
    @Mapping(target = "blocked", ignore = true)
    @Mapping(target = "authenticated", ignore = true)
    @Mapping(target = "listCard", ignore = true)
    @Mapping(target = "defaultCard", ignore = true)
    @Mapping(target = "role", ignore = true)
    Account toEntity(AccountRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createAt", ignore = true)
    @Mapping(target = "deleteAt", ignore = true)
    @Mapping(target = "listCard", ignore = true)
    @Mapping(target = "defaultCard", ignore = true)
    Account toEntityAd(AdAccountRequest request);

    @Mapping(source = "defaultCard.numberCard", target = "defaultCard")
    AccountResponse toDTO(Account entity);

    @Mapping(source = "defaultCard.numberCard", target = "defaultCard")
    AdAccountResponse toDTOAd(Account entity);

    @Mapping(target = "passwordAccount", ignore = true)
    void updateAccount(AccountUpdateRequest request, @MappingTarget Account entity);

    void updateAccountAd(AdAccountUpdateRequest request, @MappingTarget Account entity);

}
