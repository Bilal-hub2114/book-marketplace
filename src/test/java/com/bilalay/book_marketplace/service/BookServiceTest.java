package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.BookRequest;
import com.bilalay.book_marketplace.dto.BookResponse;
import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.ConditionGrade;
import com.bilalay.book_marketplace.exception.ResourceNotFoundException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.BookRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.InjectMocks;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class BookServiceTest {

    @Mock
    private BookRepository bookRepository;

    @Mock
    private UserService userService;

    @InjectMocks
    private BookService bookService;

    @Test
    void createBook_shouldAssignSellerAndSaveBook(){
        User seller = new User();
        seller.setId(1L);
        seller.setFullName("Bilal Ay");
        seller.setCity("Istanbul");

        BookRequest request = new BookRequest();
        request.setTitle("Clean Code");
        request.setAuthor("Rober C. Martin");
        request.setPageCount(464);
        request.setPrice(new BigDecimal("250.000"));
        request.setConditionGrade(ConditionGrade.A);
        request.setDamageDescription("Temiz, cizik yok");
        request.setImageUrl("/uploads/clean-code.jpg");

        when(userService.getUserEntityById(10L)).thenReturn(seller);
        when(bookRepository.save(any(Book.class))).thenAnswer(invocation -> {
           Book b = invocation.getArgument(0);
           b.setId(100L);
           return b;
        });

        BookResponse response= bookService.createBook(10L,request);

        assertEquals(100L,response.getId());
        assertEquals("Clean Code",response.getTitle());
        assertEquals(ConditionGrade.A,response.getConditionGrade());
        verify(bookRepository).save(any(Book.class));

    }

    @Test
    void deleteBook_whneRequestedByDifferentUser_shouldThrowUnauthorizedActionException(){
        User owner = new User();
        owner.setId(10L);

        Book book = new Book();
        book.setId(100L);
        book.setSeller(owner);

        when(bookRepository.findById(100L)).thenReturn(Optional.of(book));

        assertThrows(UnauthorizedActionException.class, () -> bookService.deleteBook(100L, 99L));
        verify(bookRepository, never()).delete(any());
    }

    @Test
    void getBookById_whenNotFound_shouldThrowResourceNotFoundException(){
        when(bookRepository.findById(999L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> bookService.getBookById(999L));
    }

}
