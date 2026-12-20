
package com.cfs.flowpay.audit;

import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/audit-logs")
public class AuditLogController {

    private final AuditLogRepository repository;
    private final MerchantService merchants;

    public AuditLogController(
            AuditLogRepository repository,
            MerchantService merchants
    ) {
        this.repository = repository;
        this.merchants = merchants;
    }

    @GetMapping
    public Page<AuditLogResponse> getLogs(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Merchant merchant = merchants.authenticated(apiKey);

        if (page < 0 || size < 1 || size > 100) {
            throw new org.springframework.web.server.ResponseStatusException(
                    org.springframework.http.HttpStatus.BAD_REQUEST,
                    "Invalid pagination values"
            );
        }

        return repository
                .findByMerchantIdOrderByCreatedAtDesc(
                        merchant.id,
                        PageRequest.of(page, size)
                )
                .map(AuditLogResponse::from);
    }
}
