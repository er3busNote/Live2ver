package com.live2ver.web.payment.repository;

import com.live2ver.web.payment.domain.Payment;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentRepository extends JpaRepository<Payment, Long> {
    Optional<Payment> findByOrderUuid(String orderUuid);
}
