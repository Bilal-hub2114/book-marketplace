package com.bilalay.book_marketplace.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class DamageReportRequest {

    @NotNull(message = "Sipariş ID belirtilmelidir")
    private Long orderId;

    @NotBlank(message = "Hasar açıklaması boş bırakılamaz")
    private String description;

    private String evidenceImageUrl;

    public Long getOrderId() {
        return orderId;
    }

    public void setOrderId(Long orderId) {
        this.orderId = orderId;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getEvidenceImageUrl() {
        return evidenceImageUrl;
    }

    public void setEvidenceImageUrl(String evidenceImageUrl) {
        this.evidenceImageUrl = evidenceImageUrl;
    }
}
