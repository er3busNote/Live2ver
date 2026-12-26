package com.live2ver.web.payment.repository;

import com.live2ver.web.payment.domain.PaymentProduct;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PaymentProductRepository extends JpaRepository<PaymentProduct, Long> {
    List<PaymentProduct> findByActiveTrueOrderBySortOrderAsc();
}
