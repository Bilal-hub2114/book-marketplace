package com.bilalay.book_marketplace.repository;

import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;

public interface BookRepository extends JpaRepository<Book, Long> {

    List<Book> findByIsSoldFalseOrderByCreatedAtDesc();

    List<Book> findBySellerIdOrderByCreatedAtDesc(Long sellerId);

    @Query("SELECT b FROM Book b WHERE b.isSold = false " +
            "AND (:title IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :title, '%'))) " +
            "AND (:author IS NULL OR LOWER(b.author) LIKE LOWER(CONCAT('%', :author, '%'))) " +
            "AND (:conditionGrade IS NULL OR b.conditionGrade = :conditionGrade) " +
            "AND (:maxPageCount IS NULL OR b.pageCount <= :maxPageCount) " +
            "AND (:minPrice IS NULL OR b.price >= :minPrice) " +
            "AND (:maxPrice IS NULL OR b.price <= :maxPrice) " +
            "ORDER BY b.createdAt DESC")
    List<Book> searchBooks(@Param("title") String title,
                           @Param("author") String author,
                           @Param("conditionGrade") ConditionGrade conditionGrade,
                           @Param("maxPageCount") Integer maxPageCount,
                           @Param("minPrice") BigDecimal minPrice,
                           @Param("maxPrice") BigDecimal maxPrice);
}