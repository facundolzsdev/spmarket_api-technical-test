package com.fdev.spmarket.model.dto;

import com.fdev.spmarket.model.enums.SaleState;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record SaleResponseDTO(
        Long id,
        LocalDate date,
        SaleState state,

        Long storeId,

        Set<SaleDetailResponseDTO> details,

        BigDecimal total
) {}

