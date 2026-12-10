package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.OrderRequest;
import com.bilalay.book_marketplace.dto.OrderResponse;
import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.entity.Order;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.OrderStatus;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.BookRepository;
import com.bilalay.book_marketplace.repository.OrderRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OrderServiceTest {

    @Mock
    private OrderRepository orderRepository;

    @Mock
    private BookService bookService;

    @Mock
    private UserService userService;

    @Mock
    private BookRepository bookRepository;

    @InjectMocks
    private OrderService orderService;

    @Test
    void createOrder_shouldMarkBookAsSoldAndCreatePendingOrder() {
        User seller = new User();
        seller.setId(1L);
        seller.setFullName("Satici");

        User buyer = new User();
        buyer.setId(2L);
        buyer.setFullName("Alici");

        Book book = new Book();
        book.setId(50L);
        book.setTitle("1984");
        book.setPrice(new BigDecimal("120.00"));
        book.setSold(false);
        book.setSeller(seller);

        OrderRequest request = new OrderRequest();
        request.setBookId(50L);
        request.setShippingAddress("Kadikoy, Istanbul");

        when(userService.getUserEntityById(2L)).thenReturn(buyer);
        when(bookService.getBookEntityById(50L)).thenReturn(book);
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> {
            Order o = invocation.getArgument(0);
            o.setId(500L);
            return o;
        });

        OrderResponse response = orderService.createOrder(2L, request);

        assertTrue(book.isSold());
        assertEquals(OrderStatus.PENDING, response.getStatus());
        assertEquals(new BigDecimal("120.00"), response.getTotalPrice());
        verify(bookRepository).save(book);
        verify(orderRepository).save(any(Order.class));
    }

    @Test
    void createOrder_whenBookAlreadySold_shouldThrowException() {
        User buyer = new User();
        buyer.setId(2L);

        Book book = new Book();
        book.setId(50L);
        book.setSold(true);

        OrderRequest request = new OrderRequest();
        request.setBookId(50L);
        request.setShippingAddress("Istanbul");

        when(userService.getUserEntityById(2L)).thenReturn(buyer);
        when(bookService.getBookEntityById(50L)).thenReturn(book);

        assertThrows(DuplicateEmailException.class, () -> orderService.createOrder(2L, request));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void createOrder_whenBuyerIsSeller_shouldThrowUnauthorizedActionException() {
        User user = new User();
        user.setId(1L);

        Book book = new Book();
        book.setId(50L);
        book.setSold(false);
        book.setSeller(user);

        OrderRequest request = new OrderRequest();
        request.setBookId(50L);
        request.setShippingAddress("Istanbul");

        when(userService.getUserEntityById(1L)).thenReturn(user);
        when(bookService.getBookEntityById(50L)).thenReturn(book);

        assertThrows(UnauthorizedActionException.class, () -> orderService.createOrder(1L, request));
        verify(orderRepository, never()).save(any());
    }

    @Test
    void updateOrderStatus_whenCancelled_shouldRelistBookAsAvailable() {
        User seller = new User();
        seller.setId(1L);
        seller.setFullName("Satici");

        User buyer = new User();
        buyer.setId(2L);
        buyer.setFullName("Alici");

        Book book = new Book();
        book.setId(50L);
        book.setTitle("Sefiller");
        book.setSold(true);
        book.setSeller(seller);

        Order order = new Order();
        order.setId(500L);
        order.setBook(book);
        order.setBuyer(buyer);
        order.setStatus(OrderStatus.PENDING);

        when(orderRepository.findById(500L)).thenReturn(Optional.of(order));
        when(orderRepository.save(any(Order.class))).thenAnswer(invocation -> invocation.getArgument(0));

        OrderResponse response = orderService.updateOrderStatus(500L, 1L, OrderStatus.CANCELLED);

        assertFalse(book.isSold());
        assertEquals(OrderStatus.CANCELLED, response.getStatus());
        verify(bookRepository).save(book);
    }
}