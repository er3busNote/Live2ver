package com.live2ver.web.payment.controller;

import com.live2ver.web.common.response.ApiResponse;
import com.live2ver.web.common.security.SecurityUtils;
import com.live2ver.web.payment.domain.Payment;
import com.live2ver.web.payment.domain.PaymentProduct;
import com.live2ver.web.payment.domain.PaymentRefund;
import com.live2ver.web.payment.dto.ConfirmPaymentRequest;
import com.live2ver.web.payment.dto.CreateOrderRequest;
import com.live2ver.web.payment.dto.RefundRequest;
import com.live2ver.web.payment.service.PaymentService;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/payments")
public class PaymentController {
    private final PaymentService paymentService;

    public PaymentController(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @GetMapping("/products")
    public ApiResponse<List<PaymentProduct>> getProducts() {
        return ApiResponse.ok(paymentService.getProducts());
    }

    @PostMapping("/orders")
    public ResponseEntity<ApiResponse<Payment>> createOrder(@Valid @RequestBody CreateOrderRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
            .body(ApiResponse.created("결제 주문이 생성되었습니다.",
                paymentService.createOrder(SecurityUtils.getCurrentMemberId(), request)));
    }

    @PostMapping("/confirm")
    public ApiResponse<Payment> confirm(@Valid @RequestBody ConfirmPaymentRequest request) {
        return ApiResponse.ok("결제가 승인되었습니다.",
            paymentService.confirmPayment(SecurityUtils.getCurrentMemberId(), request));
    }

    @PostMapping("/{paymentId}/refund")
    public ApiResponse<PaymentRefund> refund(
        @PathVariable Long paymentId,
        @RequestBody(required = false) RefundRequest request
    ) {
        return ApiResponse.ok("환불이 완료되었습니다.",
            paymentService.refundPayment(
                SecurityUtils.getCurrentMemberId(),
                paymentId,
                request == null ? null : request.reason(),
                SecurityUtils.isAdmin()
            ));
    }

    @PostMapping("/webhooks/{provider}")
    public ApiResponse<Void> webhook(
        @PathVariable String provider,
        @RequestHeader(value = "X-Signature", required = false) String signature,
        @RequestBody String rawBody
    ) {
        paymentService.handleWebhook(provider, signature, rawBody);
        return ApiResponse.okMessage("웹훅이 처리되었습니다.");
    }
}
