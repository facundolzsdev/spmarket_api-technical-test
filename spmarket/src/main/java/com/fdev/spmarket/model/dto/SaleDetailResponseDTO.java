package com.fdev.spmarket.model.dto;

import java.math.BigDecimal;

public record SaleDetailResponseDTO(
        Long id,

        Long productId,
        String productName,
        Integer productQuantity,
        BigDecimal productPrice,

        BigDecimal subTotal
) {}