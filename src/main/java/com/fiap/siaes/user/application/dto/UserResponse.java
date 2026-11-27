package com.fiap.siaes.user.application.dto;

import com.fiap.siaes.customer.application.dto.CustomerReferenceResponse;
import com.fiap.siaes.user.domain.model.User;
import com.fiap.siaes.user.domain.model.enums.UserRole;
import com.fiap.siaes.user.domain.model.vo.UserId;
import lombok.Builder;

@Builder
public record UserResponse(
        UserId id,
        String name,
        String email,
        UserRole role,
        CustomerReferenceResponse customer) {

    public static UserResponse from(User user, CustomerReferenceResponse customer) {
        return UserResponse.builder()
                .id(user.getId())
                .name(user.getName())
                .email(user.getEmail())
                .role(user.getRole())
                .customer(customer)
                .build();
    }
}
