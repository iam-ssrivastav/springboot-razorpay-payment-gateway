package com.payment.razorpay.service;

import com.payment.razorpay.config.RazorpayConfig;
import com.razorpay.Order;
import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

/**
 * Service for Razorpay payment operations.
 * Handles order creation and payment verification.
 * 
 * @author Shivam Srivastav
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class RazorpayService {

    private final RazorpayClient razorpayClient;
    private final RazorpayConfig razorpayConfig;

    /**
     * Creates a new Razorpay order.
     * 
     * @param amountInPaise Amount in paise (smallest currency unit)
     * @param currency      Currency code (e.g., "INR")
     * @param receipt       Unique receipt/reference number
     * @return The Razorpay order ID
     * @throws RazorpayException if order creation fails
     */
    public String createOrder(int amountInPaise, String currency, String receipt) throws RazorpayException {
        JSONObject orderRequest = new JSONObject();
        orderRequest.put("amount", amountInPaise);
        orderRequest.put("currency", currency);
        orderRequest.put("receipt", receipt);
        orderRequest.put("payment_capture", 1); // Auto capture payment

        log.info("Creating Razorpay order: amount={}, currency={}, receipt={}",
                amountInPaise, currency, receipt);

        Order order = razorpayClient.orders.create(orderRequest);
        String orderId = order.get("id").toString();

        log.info("Razorpay order created: {}", orderId);
        return orderId;
    }

    /**
     * Verifies the payment signature to ensure payment authenticity.
     * 
     * @param razorpayOrderId   The Razorpay order ID
     * @param razorpayPaymentId The Razorpay payment ID
     * @param razorpaySignature The signature to verify
     * @return true if signature is valid, false otherwise
     */
    public boolean verifyPaymentSignature(String razorpayOrderId, String razorpayPaymentId,
            String razorpaySignature) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", razorpayOrderId);
            attributes.put("razorpay_payment_id", razorpayPaymentId);
            attributes.put("razorpay_signature", razorpaySignature);

            boolean isValid = Utils.verifyPaymentSignature(attributes, razorpayConfig.getKeySecret());

            log.info("Payment signature verification: orderId={}, paymentId={}, isValid={}",
                    razorpayOrderId, razorpayPaymentId, isValid);

            return isValid;
        } catch (RazorpayException e) {
            log.error("Payment signature verification failed", e);
            return false;
        }
    }

    /**
     * Gets the Razorpay Key ID for client-side use.
     * 
     * @return The Razorpay Key ID
     */
    public String getKeyId() {
        return razorpayConfig.getKeyId();
    }
}
