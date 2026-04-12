package com.project.billingsoftware.service.impl;

import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

import com.project.billingsoftware.service.OrderService;
import com.project.billingsoftware.entity.OrderEntity;
import com.project.billingsoftware.entity.OrderItemEntity;
import com.project.billingsoftware.entity.ItemEntity;
import com.project.billingsoftware.io.*;
import com.project.billingsoftware.repository.OrderEntityRepository;
import com.project.billingsoftware.repository.ItemRepository;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class OrderServiceImpl implements OrderService {

    private final OrderEntityRepository orderEntityRepository;
    private final ItemRepository itemRepository;

    @Override
    public OrderResponse createOrder(OrderRequest request) {
        
        double subtotal = 0.0;
        List<OrderItemEntity> orderItems = new ArrayList<>();

        for (OrderRequest.OrderItemRequest cartItem : request.getCartItems()) {
            ItemEntity dbItem = itemRepository.findByItemId(cartItem.getItemId())
                    .orElseThrow(() -> new RuntimeException("Item not found: " + cartItem.getItemId()));

            // Safe conversion for math
            Double itemPrice = Double.valueOf(dbItem.getPrice().toString());
            
            double itemTotal = itemPrice * cartItem.getQuantity();
            subtotal += itemTotal;

            OrderItemEntity orderItemEntity = OrderItemEntity.builder()
                    .itemId(dbItem.getItemId())
                    .name(dbItem.getName())
                    .price(itemPrice) 
                    .quantity(cartItem.getQuantity())
                    .build();

            orderItems.add(orderItemEntity);
        }

        double tax = subtotal * 0.05; 
        double grandTotal = subtotal + tax;

        OrderEntity newOrder = OrderEntity.builder()
//                .orderId("ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase())
                .orderId("ORD" + System.currentTimeMillis())
                .customerName(request.getCustomerName())
                .phoneNumber(request.getPhoneNumber())
                .subtotal(subtotal)
                .tax(tax)
                .grandTotal(grandTotal)
                .paymentMethod(PaymentMethod.valueOf(request.getPaymentMethod()))
                .build();

        // Link child items to parent order
        for (OrderItemEntity item : orderItems) {
            item.setOrder(newOrder); 
        }
        newOrder.setItems(orderItems);

        PaymentDetails paymentDetails = new PaymentDetails();
        paymentDetails.setStatus(newOrder.getPaymentMethod() == PaymentMethod.CASH ?
                PaymentDetails.PaymentStatus.COMPLETED : PaymentDetails.PaymentStatus.PENDING);
        newOrder.setPaymentDetails(paymentDetails);

        newOrder = orderEntityRepository.save(newOrder);
        return convertToResponse(newOrder);
    }

    private OrderResponse convertToResponse(OrderEntity newOrder) {
        return OrderResponse.builder()
            .orderId(newOrder.getOrderId())
            .customerName(newOrder.getCustomerName())
            .phoneNumber(newOrder.getPhoneNumber())
            .subtotal(newOrder.getSubtotal())
            .tax(newOrder.getTax())
            .grandTotal(newOrder.getGrandTotal())
            .paymentMethod(newOrder.getPaymentMethod())
            .items(newOrder.getItems().stream()
                    .map(this::convertToItemResponse)
                    .collect(Collectors.toList()))
            .paymentDetails(newOrder.getPaymentDetails())
            .createdAt(newOrder.getCreatedAt())
            .build();
    }

    private OrderResponse.OrderItemResponse convertToItemResponse(OrderItemEntity orderItemEntity) {
        return OrderResponse.OrderItemResponse.builder()
            .itemId(orderItemEntity.getItemId())
            .name(orderItemEntity.getName())
            .price(orderItemEntity.getPrice())
            .quantity(orderItemEntity.getQuantity())
            .build();
    }

    @Override
    public void deleteOrder(String orderId) {
        OrderEntity existingOrder = orderEntityRepository.findByOrderId(orderId)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        orderEntityRepository.delete(existingOrder);
    }

    @Override
    public List<OrderResponse> getLatestOrders() {
        return orderEntityRepository.findAllByOrderByCreatedAtDesc()
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    @Override
    public OrderResponse verifyPayment(PaymentVerificationRequest request) {
        OrderEntity existingOrder = orderEntityRepository.findByOrderId(request.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));

        if (!verifyRazorpaySignature(request.getRazorpayOrderId(),
                request.getRazorpayPaymentId(),
                request.getRazorpaySignature())) {
            throw new RuntimeException("Payment verification failed");
        }

        PaymentDetails paymentDetails = existingOrder.getPaymentDetails();
        paymentDetails.setRazorpayOrderId(request.getRazorpayOrderId());
        paymentDetails.setRazorpayPaymentId(request.getRazorpayPaymentId());
        paymentDetails.setRazorpaySignature(request.getRazorpaySignature());
        paymentDetails.setStatus(PaymentDetails.PaymentStatus.COMPLETED);

        existingOrder = orderEntityRepository.save(existingOrder);
        return convertToResponse(existingOrder);
    }

    @Override
    public Double sumSalesByDate(LocalDate date) {
        return orderEntityRepository.sumSalesByDate(date);
    }

    @Override
    public Long countByOrderDate(LocalDate date) {
        return orderEntityRepository.countByOrderDate(date);
    }

    @Override
    public List<OrderResponse> findRecentOrders() {
        return orderEntityRepository.findRecentOrders(PageRequest.of(0, 5))
                .stream()
                .map(this::convertToResponse)
                .collect(Collectors.toList());
    }

    private boolean verifyRazorpaySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        return true;
    }
}