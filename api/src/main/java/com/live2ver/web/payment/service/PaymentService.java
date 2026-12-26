package com.live2ver.web.payment.service;

import com.live2ver.web.common.event.OutboxService;
import com.live2ver.web.common.exception.BusinessException;
import com.live2ver.web.common.exception.ErrorCode;
import com.live2ver.web.payment.domain.Payment;
import com.live2ver.web.payment.domain.PaymentProduct;
import com.live2ver.web.payment.domain.PaymentRefund;
import com.live2ver.web.payment.dto.ConfirmPaymentRequest;
import com.live2ver.web.payment.dto.CreateOrderRequest;
import com.live2ver.web.payment.repository.PaymentProductRepository;
import com.live2ver.web.payment.repository.PaymentRefundRepository;
import com.live2ver.web.payment.repository.PaymentRepository;
import com.live2ver.web.wallet.enums.CurrencyType;
import com.live2ver.web.wallet.enums.TransactionType;
import com.live2ver.web.wallet.service.WalletService;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class PaymentService {
    private final PaymentProductRepository productRepository;
    private final PaymentRepository paymentRepository;
    private final PaymentRefundRepository refundRepository;
    private final WalletService walletService;
    private final OutboxService outboxService;
    private final String webhookSecret;

    public PaymentService(
        PaymentProductRepository productRepository,
        PaymentRepository paymentRepository,
        PaymentRefundRepository refundRepository,
        WalletService walletService,
        OutboxService outboxService,
        @Value("${app.payment.webhook-secret}") String webhookSecret
    ) {
        this.productRepository = productRepository;
        this.paymentRepository = paymentRepository;
        this.refundRepository = refundRepository;
        this.walletService = walletService;
        this.outboxService = outboxService;
        this.webhookSecret = webhookSecret;
    }

    @Transactional(readOnly = true)
    public List<PaymentProduct> getProducts() {
        return productRepository.findByActiveTrueOrderBySortOrderAsc();
    }

    @Transactional
    public Payment createOrder(Long memberId, CreateOrderRequest request) {
        PaymentProduct product = productRepository.findById(request.productId())
            .filter(PaymentProduct::isActive)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "결제 상품을 찾을 수 없습니다."));
        return paymentRepository.save(new Payment(
            memberId,
            product.getProductId(),
            request.provider().toUpperCase(),
            product.getPriceAmount(),
            product.totalCoins(),
            product.getCurrencyCode()
        ));
    }

    @Transactional
    public Payment confirmPayment(Long memberId, ConfirmPaymentRequest request) {
        Payment payment = paymentRepository.findByOrderUuid(request.orderUuid())
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "주문을 찾을 수 없습니다."));
        if (!payment.getMemberId().equals(memberId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if ("APPROVED".equals(payment.getPaymentStatus())) {
            return payment; // idempotent return
        }
        if (!"PENDING".equals(payment.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATE_TRANSITION, "승인할 수 없는 결제 상태입니다.");
        }
        payment.approve(request.providerTransactionId());
        walletService.credit(
            memberId,
            CurrencyType.COIN,
            payment.getCoinAmount(),
            TransactionType.CHARGE,
            "payment:" + payment.getOrderUuid(),
            "PAYMENT",
            payment.getOrderUuid()
        );
        outboxService.enqueue("PAYMENT", payment.getOrderUuid(), "PAYMENT_APPROVED", Map.of(
            "orderUuid", payment.getOrderUuid(),
            "memberId", memberId,
            "coinAmount", payment.getCoinAmount(),
            "amount", payment.getAmount()
        ));
        return payment;
    }

    @Transactional
    public PaymentRefund refundPayment(Long actorId, Long paymentId, String reason, boolean isAdmin) {
        Payment payment = paymentRepository.findById(paymentId)
            .orElseThrow(() -> new BusinessException(ErrorCode.NOT_FOUND, "결제 내역을 찾을 수 없습니다."));
        if (!isAdmin && !payment.getMemberId().equals(actorId)) {
            throw new BusinessException(ErrorCode.FORBIDDEN);
        }
        if (!"APPROVED".equals(payment.getPaymentStatus())) {
            throw new BusinessException(ErrorCode.INVALID_STATE_TRANSITION, "승인된 결제만 환불할 수 있습니다.");
        }
        walletService.debit(
            payment.getMemberId(),
            CurrencyType.COIN,
            payment.getCoinAmount(),
            TransactionType.REFUND,
            "refund:" + payment.getOrderUuid(),
            "PAYMENT_REFUND",
            payment.getOrderUuid()
        );
        payment.markRefunded();
        PaymentRefund refund = refundRepository.save(new PaymentRefund(paymentId, reason, payment.getAmount()));
        outboxService.enqueue("PAYMENT", payment.getOrderUuid(), "PAYMENT_REFUNDED", Map.of(
            "orderUuid", payment.getOrderUuid(),
            "memberId", payment.getMemberId(),
            "refundAmount", payment.getAmount()
        ));
        return refund;
    }

    @Transactional
    public void handleWebhook(String provider, String signature, String rawBody) {
        if (signature == null || !verifyHmacSha256(rawBody, signature)) {
            throw new BusinessException(ErrorCode.INVALID_SIGNATURE);
        }
        outboxService.enqueue("PAYMENT", provider, "PAYMENT_WEBHOOK_RECEIVED", Map.of(
            "provider", provider,
            "verified", true
        ));
    }

    public String computeSignature(String payload) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(webhookSecret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Failed to compute HMAC signature", e);
        }
    }

    private boolean verifyHmacSha256(String payload, String signature) {
        String expected = computeSignature(payload);
        return MessageDigest.isEqual(
            expected.getBytes(StandardCharsets.UTF_8),
            signature.toLowerCase().getBytes(StandardCharsets.UTF_8)
        );
    }
}
