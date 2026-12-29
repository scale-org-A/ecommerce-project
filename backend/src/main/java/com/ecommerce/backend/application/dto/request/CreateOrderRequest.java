package com.ecommerce.backend.application.dto.request;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.List;

@Data
public class CreateOrderRequest {

    @NotNull
    private Long storeId;

    @NotEmpty
    @Valid
    private List<CreateOrderItemRequest> items;
}
