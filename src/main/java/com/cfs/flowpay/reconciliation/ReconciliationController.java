
package com.cfs.flowpay.reconciliation;

import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/reconciliation")
public class ReconciliationController {

    private final ReconciliationService service;
    private final MerchantService merchants;

    public ReconciliationController(
            ReconciliationService service,
            MerchantService merchants
    ) {
        this.service = service;
        this.merchants = merchants;
    }

    @PostMapping("/run")
    public List<Reconciliation> run(
            @RequestHeader("X-Api-Key") String apiKey
    ) {
        Merchant merchant = merchants.authenticated(apiKey);

        return service.run(merchant.id);
    }

    @GetMapping
    public List<Reconciliation> list(
            @RequestHeader("X-Api-Key") String apiKey
    ) {
        Merchant merchant = merchants.authenticated(apiKey);

        return service.list(merchant.id);
    }

    @GetMapping("/{id}")
    public Reconciliation get(
            @RequestHeader("X-Api-Key") String apiKey,
            @PathVariable String id
    ) {
        Merchant merchant = merchants.authenticated(apiKey);

        return service.get(merchant.id, id);
    }
}
