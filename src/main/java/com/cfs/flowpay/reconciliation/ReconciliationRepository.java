
package com.cfs.flowpay.reconciliation;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;

public interface ReconciliationRepository
        extends JpaRepository<Reconciliation, String> {

    List<Reconciliation> findByMerchantIdOrderByCreatedAtDesc(
            String merchantId
    );
}
