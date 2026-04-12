package com.project.billingsoftware.controller;

import com.razorpay.RazorpayException;
import com.project.billingsoftware.io.OrderResponse;
import com.project.billingsoftware.io.PaymentRequest;
import com.project.billingsoftware.io.PaymentVerificationRequest;
import com.project.billingsoftware.io.RazorpayOrderResponse;
import com.project.billingsoftware.service.OrderService;
import com.project.billingsoftware.service.RazorpayService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@CrossOrigin("*")
public class PaymentController {

    private final RazorpayService razorpayService;
    private final OrderService orderService;

    @PostMapping("/create-order")
    @ResponseStatus(HttpStatus.CREATED)
    public RazorpayOrderResponse createRazorpayOrder(@RequestBody PaymentRequest request) throws RazorpayException {
        return razorpayService.createOrder(request.getAmount(), request.getCurrency());
    }

    @PostMapping("/verify")
    public OrderResponse verifyPayment(@RequestBody PaymentVerificationRequest request) {
        return orderService.verifyPayment(request);
    }
}


