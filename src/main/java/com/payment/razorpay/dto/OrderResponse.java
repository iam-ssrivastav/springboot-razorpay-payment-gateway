package com.payment.razorpay.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

/**
 * DTO for order response.
 * 
 * @author Shivam Srivastav
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    private Long orderId;
    private String razorpayOrderId;
    private String productName;
    private BigDecimal amount;
    private int amountInPaise;
    private String currency;
    private String status;
    private String razorpayKeyId;
    private String customerName;
    private String customerEmail;
}
