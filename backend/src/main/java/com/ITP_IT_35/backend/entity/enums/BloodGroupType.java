package com.ITP_IT_35.backend.entity.enums;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum BloodGroupType {

    A_POSITIVE("A+"),
    A_NEGATIVE("A-"),
    B_POSITIVE("B+"),
    B_NEGATIVE("B-"),
    AB_POSITIVE("AB+"),
    AB_NEGATIVE("AB-"),
    O_POSITIVE("O+"),
    O_NEGATIVE("O-");

    private final String dbValue;

    public static BloodGroupType fromDbValue(String value) {
        for (BloodGroupType bg : values()) {
            if (bg.dbValue.equalsIgnoreCase(value)) return bg;
        }
        throw new IllegalArgumentException("Unknown blood group: " + value);
    }
}
