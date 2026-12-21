
package com.cfs.flowpay.bankaccounts;

import com.cfs.flowpay.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/bank-accounts")
public class MerchantBankAccountController {

    private final MerchantBankAccountService service;
    private final MerchantService merchants;

    public MerchantBankAccountController(
            MerchantBankAccountService service,
            MerchantService merchants
    ) {
        this.service = service;
        this.merchants = merchants;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantBankAccountDtos.Response create(
            @RequestHeader("X-Api-Key") String key,
            @Valid @RequestBody MerchantBankAccountDtos.Create request
    ) {
        MerchantBankAccount account = service.create(
                merchants.authenticated(key).id,
                request
        );

        return MerchantBankAccountDtos.Response.from(account);
    }

    @GetMapping
    public List<MerchantBankAccountDtos.Response> list(
            @RequestHeader("X-Api-Key") String key
    ) {
        return service.list(
                        merchants.authenticated(key).id
                ).stream()
                .map(MerchantBankAccountDtos.Response::from)
                .toList();
    }

    @PostMapping("/{id}/verify")
    public MerchantBankAccountDtos.Response verify(
            @RequestHeader("X-Api-Key") String key,
            @PathVariable String id
    ) {
        MerchantBankAccount account = service.verify(
                merchants.authenticated(key).id,
                id
        );

        return MerchantBankAccountDtos.Response.from(account);
    }

    @PutMapping("/{id}/default")
    public MerchantBankAccountDtos.Response setDefault(
            @RequestHeader("X-Api-Key") String key,
            @PathVariable String id
    ) {
        MerchantBankAccount account = service.setDefault(
                merchants.authenticated(key).id,
                id
        );

        return MerchantBankAccountDtos.Response.from(account);
    }
}
