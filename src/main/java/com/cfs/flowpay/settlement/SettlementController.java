package com.cfs.flowpay.settlement;

import com.cfs.flowpay.merchant.MerchantService;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/settlements")
public class SettlementController {

    private final SettlementService service;
    private final MerchantService merchants;

    public SettlementController(
            SettlementService service,
            MerchantService merchants
    ) {
        this.service = service;
        this.merchants = merchants;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Settlement create(
            @RequestHeader("X-Api-Key") String key,
            @RequestHeader("Idempotency-Key") String ik,
            @RequestParam("bankAccountId") String bankAccountId
    ) {
        return service.create(
                merchants.authenticated(key).id,
                ik,
                bankAccountId
        );
    }

    @GetMapping
    public List<Settlement> list(
            @RequestHeader("X-Api-Key") String key
    ) {
        return service.list(
                merchants.authenticated(key).id
        );
    }
}
