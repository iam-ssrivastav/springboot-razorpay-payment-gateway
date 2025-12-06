package com.payment.razorpay.controller;

import com.payment.razorpay.dto.OrderRequest;
import com.payment.razorpay.dto.OrderResponse;
import com.payment.razorpay.entity.User;
import com.payment.razorpay.service.OrderService;
import com.razorpay.RazorpayException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;

/**
 * Controller for order operations.
 * Handles order creation and checkout flow.
 * 
 * @author Shivam Srivastav
 */
@Controller
@RequiredArgsConstructor
@Slf4j
public class OrderController {

    private final OrderService orderService;

    /**
     * Displays the checkout page for a product.
     */
    @GetMapping("/checkout")
    public String checkoutPage(@RequestParam String product,
            @RequestParam BigDecimal amount,
            @AuthenticationPrincipal User user,
            Model model) {
        model.addAttribute("productName", product);
        model.addAttribute("amount", amount);
        model.addAttribute("user", user);
        return "checkout";
    }

    /**
     * Creates a new order via API.
     */
    @PostMapping("/api/orders/create")
    @ResponseBody
    public ResponseEntity<?> createOrder(@Valid @RequestBody OrderRequest request,
            @AuthenticationPrincipal User user) {
        try {
            OrderResponse response = orderService.createOrder(request, user);
            return ResponseEntity.ok(response);
        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order", e);
            return ResponseEntity.badRequest().body("Failed to create order: " + e.getMessage());
        }
    }

    /**
     * Gets order details by ID.
     */
    @GetMapping("/api/orders/{id}")
    @ResponseBody
    public ResponseEntity<?> getOrder(@PathVariable Long id,
            @AuthenticationPrincipal User user) {
        try {
            var order = orderService.getOrderByIdAndUser(id, user);
            return ResponseEntity.ok(order);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.notFound().build();
        }
    }
}
