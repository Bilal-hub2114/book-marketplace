package com.bilalay.book_marketplace.dto;

import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public class BookResponse {

    private Long id;
    private String title;
    private String author;
    private Integer pageCount;
    private BigDecimal price;
    private ConditionGrade conditionGrade;
    private String damageDescription;
    private String imageUrl;
    private LocalDateTime createdAt;
    private UserResponse seller;

    public static BookResponse fromEntity(Book book){
        BookResponse dto = new BookResponse();
        dto.id=book.getId();
        dto.title=book.getTitle();
        dto.author=book.getAuthor();
        dto.pageCount=book.getPageCount();
        dto.conditionGrade=book.getConditionGrade();
        dto.damageDescription=book.getDamageDescription();
        dto.imageUrl=book.getImageUrl();
        dto.price = book.getPrice();
        dto.createdAt=book.getCreatedAt();
        dto.seller=UserResponse.fromEntity(book.getSeller());
        return dto;
    }
    public Long getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public Integer getPageCount() { return pageCount; }
    public BigDecimal getPrice() { return price; }
    public ConditionGrade getConditionGrade() { return conditionGrade; }
    public String getDamageDescription() { return damageDescription; }
    public String getImageUrl() { return imageUrl; }
    public LocalDateTime getCreatedAt() { return createdAt; }
    public UserResponse getSeller() { return seller; }
}
