package com.ITP_IT_35.backend.dto.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.UUID;

@Data @Builder @NoArgsConstructor @AllArgsConstructor
public class PharmacyResponse {

    private UUID    pharmacyId;
    private String  name;
    private String  location;
    private boolean available;
    private String  contactNumber;
    private String  openingHours;
    private List<InventoryItem> inventory;

    @Data @Builder @NoArgsConstructor @AllArgsConstructor
    public static class InventoryItem {
        private UUID       inventoryId;
        private String     medicineName;
        private String     genericName;
        private String     category;
        private int        quantity;
        private String     unit;
        private BigDecimal unitPrice;
        private LocalDate  expiryDate;
        private int        reorderLevel;
        private String     stockStatus;   // OUT_OF_STOCK | LOW_STOCK | SUFFICIENT
        private OffsetDateTime updatedAt;
    }
}
