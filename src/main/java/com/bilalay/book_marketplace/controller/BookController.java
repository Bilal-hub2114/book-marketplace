package com.bilalay.book_marketplace.controller;

import com.bilalay.book_marketplace.dto.BookRequest;
import com.bilalay.book_marketplace.dto.BookResponse;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import com.bilalay.book_marketplace.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/api/books")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService) {
        this.bookService = bookService;
    }

    @PostMapping
    public ResponseEntity<BookResponse> createBook(
            @RequestParam Long sellerId,
            @Valid @RequestBody BookRequest request) {
        return new ResponseEntity<>(bookService.createBook(sellerId, request), HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<BookResponse>> getAllBooks() {
        return ResponseEntity.ok(bookService.getAllBooks());
    }

    @GetMapping("/{id}")
    public ResponseEntity<BookResponse> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<BookResponse>> getBooksBySeller(@PathVariable Long sellerId) {
        return ResponseEntity.ok(bookService.getBooksBySeller(sellerId));
    }

    @GetMapping("/search")
    public ResponseEntity<List<BookResponse>> searchBooks(
            @RequestParam(required = false) String title,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) ConditionGrade conditionGrade,
            @RequestParam(required = false) Integer maxPageCount,
            @RequestParam(required = false) BigDecimal minPrice,
            @RequestParam(required = false) BigDecimal maxPrice) {
        return ResponseEntity.ok(bookService.searchBooks(title, author, conditionGrade, maxPageCount, minPrice, maxPrice));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteBook(
            @PathVariable Long id,
            @RequestParam Long sellerId) {
        bookService.deleteBook(id, sellerId);
        return ResponseEntity.noContent().build();
    }
}