package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.dto.OrderResponse;
import com.bilalay.book_marketplace.dto.OrderRequest;
import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.entity.Order;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.OrderStatus;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.ResourceNotFoundException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.BookRepository;
import com.bilalay.book_marketplace.repository.OrderRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final BookService bookService;
    private final UserService userService;
    private final BookRepository bookRepository;

    public OrderService(OrderRepository orderRepository, BookService bookService,UserService userService,BookRepository bookRepository){
        this.orderRepository = orderRepository;
        this.bookService= bookService;
        this.userService=userService;
        this.bookRepository=bookRepository;
    }

    @Transactional
    public OrderResponse createOrder(Long buyerId, OrderRequest request){
        User buyer= userService.getUserEntityById(buyerId);
        Book book = bookService.getBookEntityById(request.getBookId());

        if(book.isSold()){
            throw new DuplicateEmailException("Bu kitap zaten satılmış.");
        }
        if(book.getSeller().getId().equals(buyerId)){
            throw new UnauthorizedActionException("Kendi ilanınızı satın alamazsanız.");
        }

        book.setSold(true);
        bookRepository.save(book);

        Order order =new Order();
        order.setBook(book);
        order.setBuyer(buyer);
        order.setTotalPrice(book.getPrice());
        order.setShippingAddress(request.getShippingAddress().trim());
        order.setStatus(OrderStatus.PENDING);

        Order savedOrder = orderRepository.save(order);
        return OrderResponse.fromEntity(savedOrder);

    }
    public Order getOrderEntityById(Long id) {
        return orderRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Sipariş bulunamadı, ID: " + id));
    }

    public OrderResponse getOrderById(Long id) {
        return OrderResponse.fromEntity(getOrderEntityById(id));
    }

    public List<OrderResponse> getOrdersByBuyer(Long buyerId) {
        userService.getUserEntityById(buyerId);
        return orderRepository.findByBuyerIdOrderByCreatedAtDesc(buyerId).stream()
                .map(OrderResponse::fromEntity)
                .toList();
    }

    public List<OrderResponse> getOrdersBySeller(Long sellerId) {
        userService.getUserEntityById(sellerId);
        return orderRepository.findByBookSellerIdOrderByCreatedAtDesc(sellerId).stream()
                .map(OrderResponse::fromEntity)
                .toList();
    }

    @Transactional
    public OrderResponse updateOrderStatus(Long orderId, Long sellerId, OrderStatus newStatus) {
        Order order = getOrderEntityById(orderId);

        if (!order.getBook().getSeller().getId().equals(sellerId)) {
            throw new UnauthorizedActionException("Bu siparişin durumunu güncelleme yetkiniz yok.");
        }

        order.setStatus(newStatus);
        if (newStatus == OrderStatus.CANCELLED) {
            Book book = order.getBook();
            book.setSold(false);
            bookRepository.save(book);
        }

        return OrderResponse.fromEntity(orderRepository.save(order));
    }
}
