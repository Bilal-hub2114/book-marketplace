package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.BookRequest;
import com.bilalay.book_marketplace.dto.BookResponse;
import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import com.bilalay.book_marketplace.exception.ResourceNotFoundException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final UserService userService;

    public BookService(BookRepository bookRepository, UserService userService) {
        this.bookRepository = bookRepository;
        this.userService = userService;
    }

    public BookResponse createBook(Long sellerId, BookRequest request) {
        User seller = userService.getUserEntityById(sellerId);

        Book book = new Book();
        book.setTitle(request.getTitle().trim());
        book.setAuthor(request.getAuthor().trim());
        book.setPageCount(request.getPageCount());
        book.setPrice(request.getPrice());
        book.setConditionGrade(request.getConditionGrade());
        book.setDamageDescription(request.getDamageDescription());
        book.setImageUrl(request.getImageUrl());
        book.setSeller(seller);

        Book savedBook = bookRepository.save(book);
        return BookResponse.fromEntity(savedBook);
    }

    public List<BookResponse> getAllBooks() {
        return bookRepository.findByIsSoldFalseOrderByCreatedAtDesc().stream()
                .map(BookResponse::fromEntity)
                .toList();
    }

    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitap ilanı bulunamadı, ID: " + id));
        return BookResponse.fromEntity(book);
    }

    public List<BookResponse> getBooksBySeller(Long sellerId) {
        userService.getUserEntityById(sellerId);
        return bookRepository.findBySellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(BookResponse::fromEntity)
                .toList();
    }

    public List<BookResponse> searchBooks(String title, String author, ConditionGrade conditionGrade, Integer maxPageCount, BigDecimal minPrice, BigDecimal maxPrice) {
        return bookRepository.searchBooks(title, author, conditionGrade, maxPageCount, minPrice, maxPrice).stream()
                .map(BookResponse::fromEntity)
                .toList();
    }

    public void deleteBook(Long bookId, Long sellerId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new ResourceNotFoundException("Kitap ilanı bulunamadı, ID: " + bookId));

        if (!book.getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedActionException("Bu ilanı silme yetkiniz yok.");
        }

        bookRepository.delete(book);
    }
    public Book getBookEntityById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Kitap ilanı bulunamadı, ID: " + id));
    }
}