package com.example.Project2.mapper;

import com.example.Project2.dto.UserResponse.SpendingResponse;
import com.example.Project2.entity.Spending;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface SpendingMapper {
    SpendingResponse toDTO(Spending entity);
}
