package com.cfs.flowpay.payment;

import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/transactionspay")
public class TransactionControllerPay {

    private final PaymentRepository paymentRepository;
    private final MerchantService merchantService;

    public TransactionControllerPay(
            PaymentRepository paymentRepository,
            MerchantService merchantService
    ) {
        this.paymentRepository = paymentRepository;
        this.merchantService = merchantService;
    }

    @GetMapping
    public Page<TransactionResponse> getTransactions(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Merchant merchant = merchantService.authenticated(apiKey);

        if (page < 0 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    HttpStatus.BAD_REQUEST,
                    "Page must be non-negative and size must be between 1 and 100"
            );
        }

        Pageable pageable = PageRequest.of(page, size);

        Page<Payment> payments;

        if (status != null && !status.isBlank()) {
            payments =
                    paymentRepository
                            .findByMerchantIdAndStatusOrderByCreatedAtDesc(
                                    merchant.id,
                                    status.trim().toUpperCase(),
                                    pageable
                            );
        } else {
            payments =
                    paymentRepository.findByMerchantIdOrderByCreatedAtDesc(
                            merchant.id,
                            pageable
                    );
        }

        return payments.map(TransactionResponse::from);
    }
}
