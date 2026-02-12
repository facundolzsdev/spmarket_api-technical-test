package com.fdev.spmarket.mapper;

import com.fdev.spmarket.model.domain.SaleDetail;
import com.fdev.spmarket.model.dto.SaleDetailResponseDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface SaleDetailMapper {

    /**
     * Maps a {@link SaleDetail} entity to a {@link SaleDetailResponseDTO}.
     * Includes product information and the calculated subtotal.
     * * @param detail The entity source to map from.
     *
     * @return A DTO containing the sale detail information and product details.
     */
    @Mapping(source = "product.id", target = "productId")
    @Mapping(source = "product.name", target = "productName")
    @Mapping(source = "productPrice", target = "productPrice")
    @Mapping(source = "productQuantity", target = "productQuantity")
    @Mapping(source = "subTotal", target = "subTotal")
    SaleDetailResponseDTO toResponseDTO(SaleDetail detail);

}