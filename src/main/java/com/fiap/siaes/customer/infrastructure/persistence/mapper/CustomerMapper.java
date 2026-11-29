package com.fiap.siaes.customer.infrastructure.persistence.mapper;

import com.fiap.siaes.customer.application.dto.CustomerResponse;
import com.fiap.siaes.customer.domain.model.Customer;
import com.fiap.siaes.customer.domain.model.vo.CustomerId;
import com.fiap.siaes.customer.infrastructure.persistence.entity.CustomerJpaEntity;
import com.fiap.siaes.customer.infrastructure.persistence.projection.ListCustomerProjection;
import com.fiap.siaes.sk.document.domain.Document;
import lombok.experimental.UtilityClass;

import static java.util.Objects.isNull;

@UtilityClass
public class CustomerMapper {

    public static CustomerJpaEntity toEntity(Customer customer) {
        if (isNull(customer))
            return null;

        return CustomerJpaEntity.builder()
                .id(customer.getId())
                .document(customer.getDocument().getValue())
                .name(customer.getName())
                .phone(customer.getPhone())
                .email(customer.getEmail())
                .createdAt(customer.getCreatedAt())
                .updatedAt(customer.getUpdatedAt())
                .build();
    }

    public static Customer toDomain(CustomerJpaEntity entity) {
        if (isNull(entity))
            return null;

        return Customer.recreate()
                .id(entity.getId())
                .document(Document.recreate(entity.getDocument()))
                .name(entity.getName())
                .phone(entity.getPhone())
                .email(entity.getEmail())
                .createdAt(entity.getCreatedAt())
                .updatedAt(entity.getUpdatedAt())
                .build();
    }

    public static CustomerResponse toResponse(ListCustomerProjection projection) {
        Document document = Document.recreate(projection.getDocument());
        return CustomerResponse.builder()
                .id(CustomerId.from(projection.getId()))
                .document(document.getValue())
                .documentType(document.getDocumentType())
                .name(projection.getName())
                .phone(projection.getPhone())
                .email(projection.getEmail())
                .build();
    }
}
