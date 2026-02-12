package com.fdev.spmarket.model.dto;

import jakarta.validation.constraints.*;

import java.math.BigDecimal;

public record ProductDTO(
        Long id,

        @NotBlank(message = "{product.name.not-blank}")
        @Size(max = 100, message = "{product.name.size}")
        String name,

        @NotNull(message = "{product.price.notnull}")
        @Positive(message = "{product.price.positive}")
        BigDecimal price,

        @Min(value = 0, message = "{product.stock.min}")
        Integer stock
) {
}