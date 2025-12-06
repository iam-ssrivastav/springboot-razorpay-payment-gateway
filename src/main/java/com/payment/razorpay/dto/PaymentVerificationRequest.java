package com.payment.razorpay.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO for payment verification requests.
 * 
 * @author Shivam Srivastav
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PaymentVerificationRequest {

    @NotBlank(message = "Razorpay order ID is required")
    private String razorpay_order_id;

    @NotBlank(message = "Razorpay payment ID is required")
    private String razorpay_payment_id;

    @NotBlank(message = "Razorpay signature is required")
    private String razorpay_signature;
}
