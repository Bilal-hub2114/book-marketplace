package com.bilalay.book_marketplace.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotBlank;

public class OrderRequest {

    @NotNull(message = "Kitap ID belirtilmelidir")
    private Long bookId;

    @NotBlank(message="Teslimat adresi boş bırakılamaz")
    private String shippingAddress;

    public Long getBookId() {
        return bookId;
    }

    public void setBookId(Long bookId) {
        this.bookId = bookId;
    }

    public void setShippingAddress(String shippingAddress) {
        this.shippingAddress = shippingAddress;
    }

    public String getShippingAddress() {
        return shippingAddress;
    }
}
