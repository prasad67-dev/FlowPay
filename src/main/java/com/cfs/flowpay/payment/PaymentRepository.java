package com.cfs.flowpay.payment;

import com.cfs.flowpay.order.PaymentOrder;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;
import java.util.List;
import java.util.Optional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface PaymentRepository extends JpaRepository<Payment,String> {

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select e from Payment e where e.id=:id")
    Optional<Payment> lockById(@Param("id")String id);

    Optional<Payment> findByMerchantIdAndIdempotencyKey(String m,String k);

    List<Payment> findByMerchantIdOrderByCreatedAtDesc(String m);

    boolean existsByOrderIdAndStatusIn(String id, Collection<String> statuses);

    List<Payment> findTop50ByStatusAndScenarioAndResolveAtBeforeOrderByCreatedAtAsc(
            String status, String scenario, Instant now
            );

    Page<Payment> findByMerchantIdOrderByCreatedAtDesc(
            String merchantId,
            Pageable pageable
    );

    Page<Payment> findByMerchantIdAndStatusOrderByCreatedAtDesc(
            String merchantId,
            String status,
            Pageable pageable
    );

    long countByMerchantId(String merchantId);

    long countByMerchantIdAndStatus(
            String merchantId,
            String status
    );

    @Query("""
    SELECT COALESCE(SUM(p.amount), 0)
    FROM Payment p
    WHERE p.merchantId = :merchantId
      AND p.status = 'SUCCESS'
    """)
    long getSuccessfulVolume(@Param("merchantId") String merchantId);

    @Query("""
    SELECT COALESCE(SUM(p.fee), 0)
    FROM Payment p
    WHERE p.merchantId = :merchantId
      AND p.status = 'SUCCESS'
    """)
    long getTotalFees(@Param("merchantId") String merchantId);


    List<Payment>
    findByMerchantIdAndCreatedAtGreaterThanEqualAndCreatedAtLessThanOrderByCreatedAtAsc(
            String merchantId,
            Instant from,
            Instant to
    );

}
