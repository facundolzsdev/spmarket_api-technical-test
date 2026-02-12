package com.fdev.spmarket.model.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;

import java.util.Set;

public record CreateSaleDTO(
        @NotNull(message = "{sale.store.notnull}")
        Long storeId,

        @NotEmpty(message = "{sale.details.not-empty}")
        Set<SaleItemDTO> items
) {

    public record SaleItemDTO(
            @NotNull(message = "{sale_item.product.notnull}")
            Long productId,

            @NotNull(message = "{sale_item.quantity.notnull}")
            @Min(value = 1, message = "{sale_item.quantity.min}")
            Integer productQuantity
    ) {
    }

}