package com.suvastra.ecommerce.payment;

import com.razorpay.RazorpayClient;
import com.razorpay.RazorpayException;
import com.razorpay.Utils;
import com.suvastra.ecommerce.common.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.json.JSONObject;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Thin wrapper over the Razorpay Java SDK. Ships wired to sandbox/test credentials
 * (app.razorpay.key-id / key-secret) — swap in real keys via environment variables for production.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RazorpayService {

    private final RazorpayProperties razorpayProperties;

    public RazorpayOrder createOrder(String receiptId, BigDecimal amountInRupees) {
        try {
            RazorpayClient client = new RazorpayClient(razorpayProperties.getKeyId(), razorpayProperties.getKeySecret());
            long amountInPaise = amountInRupees.movePointRight(2).longValueExact();

            JSONObject request = new JSONObject();
            request.put("amount", amountInPaise);
            request.put("currency", "INR");
            request.put("receipt", receiptId);
            request.put("payment_capture", 1);

            com.razorpay.Order razorpayOrder = client.orders.create(request);
            return new RazorpayOrder(razorpayOrder.get("id"), amountInPaise, "INR");
        } catch (RazorpayException e) {
            log.error("Failed to create Razorpay order for receipt {}", receiptId, e);
            throw new BadRequestException("Unable to initialize payment gateway order: " + e.getMessage());
        }
    }

    public boolean verifySignature(String razorpayOrderId, String razorpayPaymentId, String razorpaySignature) {
        try {
            JSONObject options = new JSONObject();
            options.put("razorpay_order_id", razorpayOrderId);
            options.put("razorpay_payment_id", razorpayPaymentId);
            options.put("razorpay_signature", razorpaySignature);
            return Utils.verifyPaymentSignature(options, razorpayProperties.getKeySecret());
        } catch (RazorpayException e) {
            log.warn("Razorpay signature verification failed: {}", e.getMessage());
            return false;
        }
    }

    public record RazorpayOrder(String gatewayOrderId, long amountInPaise, String currency) {
    }
}
