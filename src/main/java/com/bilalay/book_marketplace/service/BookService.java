package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import com.bilalay.book_marketplace.repository.BookRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final UserService userService;

    public BookService(BookRepository bookRepository, UserService userService){
        this.bookRepository=bookRepository;
        this.userService=userService;
    }

    public Book createBookListing(Book book, Long sellerId){
        User seller = userService.getUserById(sellerId);
        book.setSeller(seller);
        book.setSold(false);
        return bookRepository.save(book);
    }

    public List<Book> getAvailableBooks(){
        return bookRepository.findByIsSoldFalseOrderByCreatedAtDesc();
    }

    public List<Book> searchBooks(String title, String author, ConditionGrade conditionGrade, Integer maxPageCount){
        return bookRepository.searchBooks(title,author,conditionGrade, maxPageCount);
    }

    public List<Book> getBooksBySeller(Long sellerId){
        return bookRepository.findBySellerIdOrderByCreatedAtDesc(sellerId);
    }

    public Book getBookById(Long id){

        return bookRepository.findById(id).
                orElseThrow(() -> new IllegalArgumentException("Kitap ilanı bulunamadı, ID: "+id));
    }

    public Book markAsSold(Long bookId){
        Book book = getBookById(bookId);
        book.setSold(true);
        return bookRepository.save(book);
    }

    public void deleteBook(Long bookId){
        Book book= getBookById(bookId);
        bookRepository.delete(book);
    }
}
