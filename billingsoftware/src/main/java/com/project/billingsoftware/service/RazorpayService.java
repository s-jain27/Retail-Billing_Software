package com.project.billingsoftware.service;

import com.razorpay.RazorpayException;
import com.project.billingsoftware.io.RazorpayOrderResponse;

public interface RazorpayService {

    RazorpayOrderResponse createOrder(Double amount, String currency) throws RazorpayException;
}