package com.bilalay.book_marketplace.dto;

import com.bilalay.book_marketplace.entity.Order;
import com.bilalay.book_marketplace.enums.OrderStatus;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class OrderResponse {

    private Long id;
    private BookResponse book;
    private UserResponse buyer;
    private BigDecimal totalPrice;
    private String shippingAddress;
    private OrderStatus status;
    private LocalDateTime createdAt;

    public static OrderResponse fromEntity(Order order){
        OrderResponse dto= new OrderResponse();
        dto.id=order.getId();
        dto.book=BookResponse.fromEntity(order.getBook());
        dto.buyer = UserResponse.fromEntity(order.getBuyer());
        dto.totalPrice=order.getTotalPrice();
        dto.shippingAddress=order.getShippingAddress();
        dto.status = order.getStatus();
        dto.createdAt=order.getCreatedAt();
        return dto;
    }

    public Long getId() {
        return id;
    }

    public BookResponse getBook() {
        return book;
    }

    public UserResponse getBuyer() {
        return buyer;
    }

    public BigDecimal getTotalPrice() {
        return totalPrice;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }

    public OrderStatus getStatus() {
        return status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}
