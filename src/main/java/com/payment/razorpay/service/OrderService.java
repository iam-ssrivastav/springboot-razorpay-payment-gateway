package com.payment.razorpay.service;

import com.payment.razorpay.dto.OrderRequest;
import com.payment.razorpay.dto.OrderResponse;
import com.payment.razorpay.dto.PaymentVerificationRequest;
import com.payment.razorpay.entity.Order;
import com.payment.razorpay.entity.OrderStatus;
import com.payment.razorpay.entity.Payment;
import com.payment.razorpay.entity.User;
import com.payment.razorpay.repository.OrderRepository;
import com.payment.razorpay.repository.PaymentRepository;
import com.razorpay.RazorpayException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * Service for order management operations.
 * Handles order creation, retrieval, and status updates.
 * 
 * @author Shivam Srivastav
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class OrderService {

        private final OrderRepository orderRepository;
        private final PaymentRepository paymentRepository;
        private final RazorpayService razorpayService;

        /**
         * Creates a new order for the authenticated user.
         * 
         * @param request Order creation request
         * @param user    The authenticated user
         * @return Order response with Razorpay details
         * @throws RazorpayException if Razorpay order creation fails
         */
        @Transactional
        public OrderResponse createOrder(OrderRequest request, User user) throws RazorpayException {
                // Create Razorpay order
                String receipt = "order_" + System.currentTimeMillis();
                int amountInPaise = request.getAmount().multiply(java.math.BigDecimal.valueOf(100)).intValue();

                String razorpayOrderId = razorpayService.createOrder(amountInPaise, "INR", receipt);

                // Save order in database
                Order order = Order.builder()
                                .razorpayOrderId(razorpayOrderId)
                                .productName(request.getProductName())
                                .productDescription(request.getProductDescription() != null
                                                ? request.getProductDescription()
                                                : request.getProductName())
                                .amount(request.getAmount())
                                .currency("INR")
                                .status(OrderStatus.CREATED)
                                .user(user)
                                .build();

                order = orderRepository.save(order);
                log.info("Order created: id={}, razorpayOrderId={}, user={}",
                                order.getId(), razorpayOrderId, user.getEmail());

                return OrderResponse.builder()
                                .orderId(order.getId())
                                .razorpayOrderId(razorpayOrderId)
                                .productName(order.getProductName())
                                .amount(order.getAmount())
                                .amountInPaise(amountInPaise)
                                .currency(order.getCurrency())
                                .status(order.getStatus().name())
                                .razorpayKeyId(razorpayService.getKeyId())
                                .customerName(user.getFullName())
                                .customerEmail(user.getEmail())
                                .build();
        }

        /**
         * Verifies payment and updates order status.
         * 
         * @param request Payment verification request
         * @return true if payment is verified and processed successfully
         */
        @Transactional
        public boolean verifyAndProcessPayment(PaymentVerificationRequest request) {
                // Verify signature
                boolean isValid = razorpayService.verifyPaymentSignature(
                                request.getRazorpay_order_id(),
                                request.getRazorpay_payment_id(),
                                request.getRazorpay_signature());

                if (!isValid) {
                        log.warn("Payment signature verification failed for order: {}",
                                        request.getRazorpay_order_id());
                        return false;
                }

                // Find order
                Order order = orderRepository.findByRazorpayOrderId(request.getRazorpay_order_id())
                                .orElseThrow(() -> new IllegalArgumentException("Order not found"));

                // Update order status
                order.setStatus(OrderStatus.PAID);

                // Create payment record
                Payment payment = Payment.builder()
                                .razorpayPaymentId(request.getRazorpay_payment_id())
                                .razorpayOrderId(request.getRazorpay_order_id())
                                .razorpaySignature(request.getRazorpay_signature())
                                .amount(order.getAmount())
                                .currency(order.getCurrency())
                                .status("SUCCESS")
                                .method("card")
                                .order(order)
                                .build();

                paymentRepository.save(payment);
                orderRepository.save(order);

                log.info("Payment processed successfully: paymentId={}, orderId={}",
                                request.getRazorpay_payment_id(), order.getId());

                return true;
        }

        /**
         * Gets all orders for a user.
         */
        public List<Order> getUserOrders(User user) {
                return orderRepository.findByUserOrderByCreatedAtDesc(user);
        }

        /**
         * Gets an order by ID for a specific user.
         */
        public Order getOrderByIdAndUser(Long orderId, User user) {
                return orderRepository.findByIdAndUser(orderId, user)
                                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        }

        /**
         * Gets an order by Razorpay order ID.
         */
        public Order getOrderByRazorpayOrderId(String razorpayOrderId) {
                return orderRepository.findByRazorpayOrderId(razorpayOrderId)
                                .orElseThrow(() -> new IllegalArgumentException("Order not found"));
        }

        /**
         * Marks an order as failed.
         */
        @Transactional
        public void markOrderFailed(String razorpayOrderId) {
                Order order = getOrderByRazorpayOrderId(razorpayOrderId);
                order.setStatus(OrderStatus.FAILED);
                orderRepository.save(order);
                log.info("Order marked as failed: {}", razorpayOrderId);
        }
}
