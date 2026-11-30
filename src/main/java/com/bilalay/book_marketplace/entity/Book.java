package com.bilalay.book_marketplace.entity;

import com.bilalay.book_marketplace.enums.ConditionGrade;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name= "books")

public class Book {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Kitap adı zorunludur")
    @Column(nullable=false)
    private String title;

    @NotBlank(message = "Yazar adı zorunludur")
    @Column(nullable=false)
    private String author;

    @Min(value = 1, message = "Sayfa sayısı en az 1 olmalıdır")
    private Integer pageCount;

    @NotNull(message= "Fiyat zorunludur")
    @DecimalMin(value="0.0",inclusive=false,message="Fiyat 0'dan büyük olmalıdır")
    @Column(nullable = false,precision = 10, scale=2)
    private BigDecimal price;

    @NotNull(message = "Kondisyon derecesi (A, B, C) seçilmelidir")
    @Enumerated(EnumType.STRING)
    @Column(nullable=false)
    private ConditionGrade conditionGrade;

    @Column(length = 1000)
    private String damageDescription;

    private String imageUrl;

    @Column(nullable=false)
    private boolean isSold = false;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name="seller_id",nullable=false)
    @com.fasterxml.jackson.annotation.JsonIgnoreProperties({"hibernateLazyInitializer", "handler", "password"})
    private User seller;

    @Column(updatable = false)
    private LocalDateTime createdAt;

    @PrePersist
    protected void onCreate(){
        this.createdAt= LocalDateTime.now();
    }

    public Book(){}

    public Long getId(){return id;}
    public void setId(Long id){this.id=id;}

    public String getTitle(){return title;}
    public void setTitle(String title){this.title=title;}

    public String getAuthor(){return author;}
    public void setAuthor(String author){this.author=author;}

    public Integer getPageCount(){return pageCount;}
    public void setPageCount(Integer pageCount){this.pageCount=pageCount;}

    public BigDecimal getPrice(){return price;}
    public void setPrice(BigDecimal price){this.price=price;}

    public ConditionGrade getConditionGrade(){return conditionGrade;}
    public void setConditionGrade(ConditionGrade conditionGrade){this.conditionGrade=conditionGrade;}

    public String getDamageDescription(){return damageDescription;}
    public void setDamageDescription(String damageDescription){this.damageDescription= damageDescription;}

    public String getImageUrl(){return imageUrl;}
    public void setImageUrl(String imageUrl){this.imageUrl=imageUrl;}

    public boolean isSold(){return isSold;}
    public void setSold(boolean isSold){this.isSold=isSold;}

    public User getSeller(){return seller;}
    public void setSeller(User seller){this.seller=seller;}

    public LocalDateTime getCreatedAt(){return createdAt;}

}
