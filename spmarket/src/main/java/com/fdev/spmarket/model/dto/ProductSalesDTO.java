package com.fdev.spmarket.model.dto;

import java.math.BigDecimal;

public record ProductSalesDTO(
        Long productId,
        String productName,
        Long totalSold,
        BigDecimal price
) {
}