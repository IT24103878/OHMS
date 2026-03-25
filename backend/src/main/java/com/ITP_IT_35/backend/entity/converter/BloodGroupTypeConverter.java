package com.ITP_IT_35.backend.entity.converter;

import com.ITP_IT_35.backend.entity.enums.BloodGroupType;
import jakarta.persistence.AttributeConverter;
import jakarta.persistence.Converter;

@Converter(autoApply = true)
public class BloodGroupTypeConverter implements AttributeConverter<BloodGroupType, String> {

    @Override
    public String convertToDatabaseColumn(BloodGroupType attribute) {
        return attribute == null ? null : attribute.getDbValue();
    }

    @Override
    public BloodGroupType convertToEntityAttribute(String dbData) {
        return dbData == null ? null : BloodGroupType.fromDbValue(dbData);
    }
}
