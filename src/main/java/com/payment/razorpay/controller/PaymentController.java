package com.payment.razorpay.controller;

import com.payment.razorpay.dto.PaymentVerificationRequest;
import com.payment.razorpay.entity.Order;
import com.payment.razorpay.service.OrderService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * Controller for payment operations.
 * Handles payment verification and result pages.
 * 
 * @author Shivam Srivastav
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class PaymentController {

    private final OrderService orderService;

    /**
     * Verifies payment signature and processes payment.
     */
    @PostMapping("/api/payment/verify")
    @ResponseBody
    public ResponseEntity<?> verifyPayment(@Valid @RequestBody PaymentVerificationRequest request) {
        try {
            boolean isVerified = orderService.verifyAndProcessPayment(request);

            if (isVerified) {
                return ResponseEntity.ok(Map.of(
                        "status", "success",
                        "message", "Payment verified successfully",
                        "orderId", request.getRazorpay_order_id(),
                        "paymentId", request.getRazorpay_payment_id()));
            } else {
                return ResponseEntity.badRequest().body(Map.of(
                        "status", "failed",
                        "message", "Payment verification failed"));
            }
        } catch (Exception e) {
            log.error("Payment verification error", e);
            return ResponseEntity.badRequest().body(Map.of(
                    "status", "error",
                    "message", e.getMessage()));
        }
    }

    /**
     * Displays payment success page.
     */
    @GetMapping("/payment/success")
    public String successPage(@RequestParam String orderId,
            @RequestParam String paymentId,
            Model model) {
        try {
            Order order = orderService.getOrderByRazorpayOrderId(orderId);
            model.addAttribute("order", order);
            model.addAttribute("paymentId", paymentId);
            return "success";
        } catch (Exception e) {
            return "redirect:/dashboard";
        }
    }

    /**
     * Displays payment failure page.
     */
    @GetMapping("/payment/failure")
    public String failurePage(@RequestParam(required = false) String orderId,
            @RequestParam(required = false) String reason,
            Model model) {
        if (orderId != null) {
            try {
                orderService.markOrderFailed(orderId);
            } catch (Exception e) {
                log.warn("Could not mark order as failed: {}", orderId);
            }
        }
        model.addAttribute("reason", reason != null ? reason : "Payment was cancelled or failed");
        return "failure";
    }
}
