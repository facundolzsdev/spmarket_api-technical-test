package com.fdev.spmarket.model.dto;

import jakarta.validation.constraints.NotBlank;

public record StoreDTO(
        Long id,

        @NotBlank(message = "{store.name.not-blank}")
        String name,

        @NotBlank(message = "{store.address.not-blank}")
        String address
) {}