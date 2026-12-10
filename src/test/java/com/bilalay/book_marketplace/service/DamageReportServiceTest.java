package com.bilalay.book_marketplace.service;

import com.bilalay.book_marketplace.entity.Book;
import com.bilalay.book_marketplace.dto.DamageReportRequest;
import com.bilalay.book_marketplace.dto.DamageReportResponse;
import com.bilalay.book_marketplace.entity.DamageReport;
import com.bilalay.book_marketplace.entity.Order;
import com.bilalay.book_marketplace.entity.User;
import com.bilalay.book_marketplace.enums.OrderStatus;
import com.bilalay.book_marketplace.enums.ReportStatus;
import com.bilalay.book_marketplace.exception.DuplicateEmailException;
import com.bilalay.book_marketplace.exception.UnauthorizedActionException;
import com.bilalay.book_marketplace.repository.DamageReportRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
public class DamageReportServiceTest {

    @Mock
    private DamageReportRepository damageReportRepository;

    @Mock
    private OrderService orderService;

    @Mock
    private UserService userService;

    @InjectMocks
    private DamageReportService damageReportService;

    @Test
    void createReport_whenOrderDeliveredAndBelongsToBuyer_shouldCreateOpenReport(){
        User buyer = new User();
        Book book = new Book();
        User seller = new User();

        buyer.setId(2L);

        book.setId(50L);
        book.setTitle("1984");

        seller.setId(1L);

        book.setId(50L);
        book.setTitle("1984");
        book.setSeller(seller);

        Order order =new Order();
        order.setId(500L);
        order.setBuyer(buyer);
        order.setBook(book);
        order.setStatus(OrderStatus.DELIVERED);

        DamageReportRequest request = new DamageReportRequest();
        request.setOrderId(500L);
        request.setDescription("  Arka kapakta yirtik var  ");
        request.setEvidenceImageUrl("/uploads/damage-1.jpg");

        when(orderService.getOrderEntityById(500L)).thenReturn(order);
        when(damageReportRepository.existsByOrderId(500L)).thenReturn(false);
        when(damageReportRepository.save(any(DamageReport.class))).thenAnswer(invocation -> {
            DamageReport r = invocation.getArgument(0);
            r.setId(10L);
            return r;
        });

        DamageReportResponse response = damageReportService.createReport(2L, request);

        assertEquals(10L, response.getId());
        assertEquals(ReportStatus.OPEN, response.getStatus());
        assertEquals("Arka kapakta yirtik var", response.getDescription());
        verify(damageReportRepository).save(any(DamageReport.class));
    }

    @Test
    void createReport_whenOrderNotDelivered_shouldThrowUnauthorizedActionException() {
        User buyer = new User();
        buyer.setId(2L);

        Order order = new Order();
        order.setId(500L);
        order.setBuyer(buyer);
        order.setStatus(OrderStatus.PENDING);

        DamageReportRequest request = new DamageReportRequest();
        request.setOrderId(500L);

        when(orderService.getOrderEntityById(500L)).thenReturn(order);

        assertThrows(UnauthorizedActionException.class, () -> damageReportService.createReport(2L, request));
        verify(damageReportRepository, never()).save(any());
    }

    @Test
    void createReport_whenReportAlreadyExistsForOrder_shouldThrowDuplicateException() {
        User buyer = new User();
        buyer.setId(2L);

        Order order = new Order();
        order.setId(500L);
        order.setBuyer(buyer);
        order.setStatus(OrderStatus.DELIVERED);

        DamageReportRequest request = new DamageReportRequest();
        request.setOrderId(500L);

        when(orderService.getOrderEntityById(500L)).thenReturn(order);
        when(damageReportRepository.existsByOrderId(500L)).thenReturn(true);

        assertThrows(DuplicateEmailException.class, () -> damageReportService.createReport(2L, request));
        verify(damageReportRepository, never()).save(any());
    }
}
