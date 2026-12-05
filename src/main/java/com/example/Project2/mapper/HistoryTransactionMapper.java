package com.example.Project2.mapper;

import com.example.Project2.dto.UserResponse.HistoryTransactionResponse;
import com.example.Project2.entity.HistoryTransaction;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface HistoryTransactionMapper {
    @Mapping(target = "numberCard", source = "card.numberCard")
    HistoryTransactionResponse toDTO(HistoryTransaction entity);
}
