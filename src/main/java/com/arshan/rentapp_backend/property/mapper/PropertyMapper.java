package com.arshan.rentapp_backend.property.mapper;

import com.arshan.rentapp_backend.property.Property;
import com.arshan.rentapp_backend.property.dto.CreatePropertyRequest;
import com.arshan.rentapp_backend.property.dto.PropertyResponse;
import com.arshan.rentapp_backend.property.dto.UpdatePropertyRequest;

import java.time.LocalDateTime;

public class PropertyMapper {


    public static PropertyResponse createPropertyMappingToDto(Property property) {
        return  new PropertyResponse(
                property.getId(),
                property.getSociety().getId(),
                property.getPropertyNumber(),
                property.getPropertyType(),
                property.getFloorNumber(),
                property.getisActive()
        );

    }


}
