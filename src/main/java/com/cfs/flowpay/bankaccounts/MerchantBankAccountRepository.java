package com.cfs.flowpay.bankaccounts;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface MerchantBankAccountRepository
        extends JpaRepository<MerchantBankAccount, String> {

    List<MerchantBankAccount> findByMerchantIdOrderByCreatedAtDesc(
            String merchantId
    );

    Optional<MerchantBankAccount> findByIdAndMerchantId(
            String id,
            String merchantId
    );

    boolean existsByMerchantIdAndAccountNumber(
            String merchantId,
            String accountNumber
    );
}