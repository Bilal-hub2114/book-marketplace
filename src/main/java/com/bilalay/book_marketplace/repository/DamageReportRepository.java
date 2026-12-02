package com.bilalay.book_marketplace.repository;

import  com.bilalay.book_marketplace.entity.DamageReport;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface DamageReportRepository extends JpaRepository<DamageReport,Long> {

    boolean existsByOrderId(Long orderId);

    List<DamageReport> findByOrderBuyerIdOrderByCreatedAtDesc(Long buyerId);

    List<DamageReport> findByOrderBookSellerIdOrderByCreatedAtDesc(Long sellerId);
}
