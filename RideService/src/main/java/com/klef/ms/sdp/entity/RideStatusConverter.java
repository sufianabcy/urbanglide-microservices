package com.klef.ms.sdp.entity;

import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

// Stores the status as text, and reads older rows written in other cases (for example "Completed")
@Converter
public class RideStatusConverter implements AttributeConverter<RideStatus, String> {

    @Override
    public String convertToDatabaseColumn(RideStatus status) {
        return status == null ? null : status.name();
    }

    @Override
    public RideStatus convertToEntityAttribute(String value) {
        return value == null ? null : RideStatus.valueOf(value.trim().toUpperCase());
    }
}
