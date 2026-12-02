package com.bilalay.book_marketplace.dto;

import com.bilalay.book_marketplace.entity.DamageReport;
import com.bilalay.book_marketplace.enums.ReportStatus;
import java.time.LocalDateTime;

public class DamageReportResponse {

    private Long id;
    private Long orderId;
    private String bookTitle;
    private UserResponse buyer;
    private UserResponse seller;
    private String description;
    private String evidenceImageUrl;
    private ReportStatus status;
    private LocalDateTime createdAt;

    public static DamageReportResponse fromEntity(DamageReport report){
        DamageReportResponse dto = new DamageReportResponse();
        dto.id=report.getId();
        dto.orderId=report.getOrder().getId();
        dto.bookTitle = report.getOrder().getBook().getTitle();
        dto.buyer = UserResponse.fromEntity(report.getOrder().getBuyer());
        dto.seller = UserResponse.fromEntity(report.getOrder().getBook().getSeller());
        dto.description = report.getDescription();
        dto.evidenceImageUrl = report.getEvidenceImageUrl();
        dto.status = report.getStatus();
        dto.createdAt= report.getCreatedAt();
        return dto;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public ReportStatus getStatus() {
        return status;
    }

    public String getEvidenceImageUrl() {
        return evidenceImageUrl;
    }

    public String getDescription() {
        return description;
    }

    public UserResponse getSeller() {
        return seller;
    }

    public UserResponse getBuyer() {
        return buyer;
    }

    public String getBookTitle() {
        return bookTitle;
    }

    public Long getOrderId() {
        return orderId;
    }

    public Long getId() {
        return id;
    }
}
