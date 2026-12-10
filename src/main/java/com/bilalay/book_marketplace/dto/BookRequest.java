package com.bilalay.book_marketplace.dto;

import com.bilalay.book_marketplace.enums.ConditionGrade;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.math.BigDecimal;

public class BookRequest {

    @NotBlank(message ="Kitap adı boş bırakılamaz")
    private String title;

    @NotBlank(message ="Yazar adı boş bırakalımaz")
    private String author;

    @NotNull(message ="Sayfa sayısı boş bırakılamaz")
    @Positive(message = "Sayfa sayısı pozitif olmalıdır")
    private Integer pageCount;

    @NotNull(message ="Fiyat belirtilmelidir")
    @Positive(message = "Fiyat pozitif olmalıdır")
    private BigDecimal price;

    @NotNull(message ="Kondisyon derecesi (A, B, C) seçilmelidir")
    private ConditionGrade conditionGrade;

    @NotBlank(message = "Kitap kapak fotoğrafı zorunludur.")
    private String imageUrl;

    private String damageDescription;


    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getAuthor() { return author; }
    public void setAuthor(String author) { this.author = author; }

    public Integer getPageCount() { return pageCount; }
    public void setPageCount(Integer pageCount) { this.pageCount = pageCount; }

    public BigDecimal getPrice() { return price; }
    public void setPrice(BigDecimal price) { this.price = price; }

    public ConditionGrade getConditionGrade() { return conditionGrade; }
    public void setConditionGrade(ConditionGrade conditionGrade) { this.conditionGrade = conditionGrade; }

    public String getDamageDescription() { return damageDescription; }
    public void setDamageDescription(String damageDescription) { this.damageDescription = damageDescription; }

    public String getImageUrl() { return imageUrl; }
    public void setImageUrl(String imageUrl) { this.imageUrl = imageUrl; }

}
