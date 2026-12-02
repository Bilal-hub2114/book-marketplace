package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.DamageReportRequest;
import com.bilalay.book_marketplace.dto.DamageReportResponse;
import com.bilalay.book_marketplace.entity.DamageReport;
import com.bilalay.book_marketplace.entity.Order;
import com.bilalay.book_marketplace.enums.OrderStatus;
import com.bilalay.book_marketplace.enums.ReportStatus;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.ResourceNotFoundException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.DamageReportRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class DamageReportService {
    private final DamageReportRepository damageReportRepository;
    private final OrderService orderService;
    private final UserService userService;

    public DamageReportService(DamageReportRepository damageReportRepository, OrderService orderService, UserService userService) {
        this.damageReportRepository = damageReportRepository;
        this.orderService =orderService;
        this.userService = userService;
    }

    public DamageReportResponse createReport(Long buyerId, DamageReportRequest request){
        Order order = orderService.getOrderEntityById(request.getOrderId());

        if(!order.getBuyer().getId().equals(buyerId)){
            throw new UnauthorizedActionException("Sadece kendi siparişiniz için hasar raporu oluşturabilirsiniz.");
        }

        if(order.getStatus() != OrderStatus.DELIVERED){
            throw new UnauthorizedActionException("Sadece teslim edilmiş (DELIVERED) siparişler için hasar raporu açılabilir.");
        }

        if(damageReportRepository.existsByOrderId(order.getId())){
            throw new DuplicateEmailException("Bu sipariş içn zaten bir hasar raporu oluşturulmuş.");
        }

        DamageReport report = new DamageReport();
        report.setOrder(order);
        report.setDescription(request.getDescription().trim());
        report.setEvidenceImageUrl(request.getEvidenceImageUrl());
        report.setStatus(ReportStatus.OPEN);

        return DamageReportResponse.fromEntity(damageReportRepository.save(report));
    }

    public DamageReportResponse getReportById(Long id){
        DamageReport report = damageReportRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Hasar raporu bulunamadı, ID:"+id));
        return DamageReportResponse.fromEntity(report);
    }

    public List<DamageReportResponse> getReportsByBuyer(Long buyerId){
        userService.getUserEntityById(buyerId);
        return damageReportRepository.findByOrderBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(DamageReportResponse::fromEntity)
                .toList();
    }

    public List<DamageReportResponse> getReportsBySeller(Long sellerId){
        userService.getUserEntityById(sellerId);
        return damageReportRepository.findByOrderBookSellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(DamageReportResponse::fromEntity)
                .toList();
    }

    public DamageReportResponse updateReportStatus(Long reportId, ReportStatus status){
        DamageReport report = damageReportRepository.findById(reportId)
                .orElseThrow(() -> new ResourceNotFoundException("Hasar raporu bulunmadı, ID:" +reportId));
        report.setStatus(status);
        return DamageReportResponse.fromEntity(damageReportRepository.save(report));
    }
}
