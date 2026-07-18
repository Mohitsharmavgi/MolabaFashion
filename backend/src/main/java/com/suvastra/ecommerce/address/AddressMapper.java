package com.suvastra.ecommerce.address;

import com.suvastra.ecommerce.address.dto.AddressResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface AddressMapper {
    AddressResponse toResponse(Address address);
}
