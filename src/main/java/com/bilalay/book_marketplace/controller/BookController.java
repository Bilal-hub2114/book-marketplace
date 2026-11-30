package com.bilalay.book_marketplace.controller;

import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import com.bilalay.book_marketplace.service.BookService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/books")
@CrossOrigin(origins = "*")
public class BookController {

    private final BookService bookService;

    public BookController(BookService bookService){
        this.bookService= bookService;
    }

    @PostMapping
    public ResponseEntity<Book> createBook(@Valid @RequestBody Book book, @RequestParam Long sellerId){
        Book createdBook = bookService.createBookListing(book,sellerId);
        return new ResponseEntity<>(createdBook,HttpStatus.CREATED);
    }

    @GetMapping
    public ResponseEntity<List<Book>> getAvailableBooks(){
        return ResponseEntity.ok(bookService.getAvailableBooks());
    }

    @GetMapping("/search")
    public ResponseEntity<List<Book>> searchBooks(
            @RequestParam(required= false) String title,
            @RequestParam(required =false) String author,
            @RequestParam(required = false) ConditionGrade conditionGrade,
            @RequestParam(required = false) Integer maxPageCount){
        return ResponseEntity.ok(bookService.searchBooks(title,author,conditionGrade,maxPageCount));
    }
    @GetMapping("/seller/{sellerId}")
    public ResponseEntity<List<Book>> getBooksBySeller(@PathVariable Long sellerId){
        return ResponseEntity.ok(bookService.getBooksBySeller(sellerId));
    }
    @GetMapping("/{id}")
    public ResponseEntity<Book> getBookById(@PathVariable Long id){
        return ResponseEntity.ok(bookService.getBookById(id));
    }
    @PatchMapping("/{id}/sold")
    public ResponseEntity<Book> markAsSold(@PathVariable Long id){
        return ResponseEntity.ok(bookService.markAsSold(id));
    }
    @DeleteMapping("/{id}")
    public ResponseEntity<Book> deleteBookById(@PathVariable Long id){
        bookService.deleteBook(id);
        return ResponseEntity.noContent().build();
    }
}
