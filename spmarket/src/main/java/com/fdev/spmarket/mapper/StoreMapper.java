package com.fdev.spmarket.mapper;

import com.fdev.spmarket.model.domain.Store;
import com.fdev.spmarket.model.dto.StoreDTO;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

@Mapper(componentModel = "spring")
public interface StoreMapper {

    StoreDTO toDTO(Store store);

    Store toEntity(StoreDTO dto);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    void updateFromDTO(StoreDTO dto, @MappingTarget Store store);
}