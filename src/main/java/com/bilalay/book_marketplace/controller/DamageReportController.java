package com.bilalay.book_marketplace.controller;

import com.bilalay.book_marketplace.dto.DamageReportRequest;
import com.bilalay.book_marketplace.dto.DamageReportResponse;
import com.bilalay.book_marketplace.enums.ReportStatus;
import com.bilalay.book_marketplace.service.DamageReportService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/damage-reports")
public class DamageReportController {

    private final DamageReportService damageReportService;

    public DamageReportController(DamageReportService damageReportService){
        this.damageReportService = damageReportService;
    }

    @PostMapping
    public ResponseEntity<DamageReportResponse> createReport(@RequestParam Long buyerId, @Valid @RequestBody DamageReportRequest request){
        return new ResponseEntity<>(damageReportService.createReport(buyerId,request),HttpStatus.CREATED);
    }

    @GetMapping("/{id}")
    public ResponseEntity<DamageReportResponse> getReportById(@PathVariable Long id){
        return ResponseEntity.ok(damageReportService.getReportById(id));
    }

    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<DamageReportResponse>> getReportsByBuyer(@PathVariable Long buyerId){
        return ResponseEntity.ok(damageReportService.getReportsByBuyer(buyerId));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<DamageReportResponse>> getReportsBySellerId(@PathVariable Long sellerId){
        return ResponseEntity.ok(damageReportService.getReportsBySeller(sellerId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<DamageReportResponse> updateStatus(@PathVariable Long id, @RequestParam ReportStatus status){
        return ResponseEntity.ok(damageReportService.updateReportStatus(id,status));
    }
}
