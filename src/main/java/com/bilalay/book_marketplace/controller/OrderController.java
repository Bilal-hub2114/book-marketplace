package com.bilalay.book_marketplace.controller;


import com.bilalay.book_marketplace.dto.OrderRequest;
import com.bilalay.book_marketplace.dto.OrderResponse;
import com.bilalay.book_marketplace.enums.OrderStatus;
import com.bilalay.book_marketplace.service.OrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService){
        this.orderService = orderService;
    }

    @PostMapping
    public ResponseEntity<OrderResponse> createOrder(
            @RequestParam Long buyerId,
            @Valid @RequestBody OrderRequest request){
        return new ResponseEntity<>(orderService.createOrder(buyerId,request),HttpStatus.CREATED);

    }

    @GetMapping("/{id}")
    public ResponseEntity<OrderResponse> getOrderById(@PathVariable Long id){
        return ResponseEntity.ok(orderService.getOrderById(id));
    }

    @GetMapping("/buyer/{buyerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersByBuyer(@PathVariable Long buyerId){
        return ResponseEntity.ok(orderService.getOrdersByBuyer(buyerId));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<OrderResponse>> getOrdersBySeller(@PathVariable Long sellerId){
        return ResponseEntity.ok(orderService.getOrdersBySeller(sellerId));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<OrderResponse> updateStatus(@PathVariable Long id,
                                                      @RequestParam Long sellerId,
                                                      @RequestParam OrderStatus status){
        return ResponseEntity.ok(orderService.updateOrderStatus(id,sellerId,status));
    }

}
