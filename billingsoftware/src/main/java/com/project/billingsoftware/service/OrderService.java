package com.project.billingsoftware.service;
import com.project.billingsoftware.io.PaymentVerificationRequest;
import org.springframework.data.domain.Pageable;

import com.project.billingsoftware.io.OrderRequest;
import com.project.billingsoftware.io.OrderResponse;

import java.time.LocalDate;
import java.util.List;

public interface OrderService {

    OrderResponse createOrder(OrderRequest request);

    void deleteOrder(String orderId);

    List<OrderResponse> getLatestOrders();

    OrderResponse verifyPayment(PaymentVerificationRequest request);

    Double sumSalesByDate(LocalDate date);

    Long countByOrderDate(LocalDate date);

    List<OrderResponse> findRecentOrders();
}