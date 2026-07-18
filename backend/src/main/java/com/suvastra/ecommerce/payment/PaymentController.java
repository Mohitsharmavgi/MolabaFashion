package com.suvastra.ecommerce.payment;

import com.suvastra.ecommerce.common.dto.ApiResponse;
import com.suvastra.ecommerce.payment.dto.PaymentVerifyRequest;
import com.suvastra.ecommerce.payment.dto.RazorpayOrderResponse;
import com.suvastra.ecommerce.security.UserPrincipal;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/payments")
@RequiredArgsConstructor
@Tag(name = "Payments", description = "Razorpay order creation and payment verification for online payment methods")
public class PaymentController {

    private final PaymentService paymentService;

    @PostMapping("/orders/{orderId}")
    @Operation(summary = "Create a Razorpay gateway order for an existing Suvastra order (UPI/card/net-banking/wallet)")
    public ResponseEntity<ApiResponse<RazorpayOrderResponse>> createGatewayOrder(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long orderId) {
        return ResponseEntity.ok(ApiResponse.success(paymentService.createGatewayOrder(principal.getId(), orderId)));
    }

    @PostMapping("/orders/{orderId}/verify")
    @Operation(summary = "Verify a completed Razorpay payment and confirm the order")
    public ResponseEntity<ApiResponse<Void>> verify(
            @AuthenticationPrincipal UserPrincipal principal, @PathVariable Long orderId,
            @Valid @RequestBody PaymentVerifyRequest request) {
        paymentService.verifyAndConfirm(principal.getId(), orderId, request);
        return ResponseEntity.ok(ApiResponse.message("Payment verified, order confirmed"));
    }
}
