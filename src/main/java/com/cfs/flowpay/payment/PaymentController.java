package com.cfs.flowpay.payment;

import com.cfs.flowpay.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/payments")
public class PaymentController {

    private final PaymentService service;
    private final MerchantService merchants;

    public PaymentController(PaymentService service, MerchantService merchants) {
        this.service = service;
        this.merchants = merchants;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Payment create(@RequestHeader("X-Api-Key") String key,
                          @RequestHeader("Idempotency-Key") String ik,
                          @Valid @RequestBody PaymentDtos.Create r
    )
    {
        return service.create(merchants.authenticated(key).id,ik,r);
    }


    @GetMapping("/{id}")
    public Payment get(@RequestHeader("X-Api-Key") String key,@PathVariable String id)
    {
        return service.get(merchants.authenticated(key).id,id);
    }

    @PostMapping("/{id}/process")
    public Payment process(@RequestHeader("X-Api-Key") String key,@PathVariable String id)
    {
        return service.process(merchants.authenticated(key).id,id);
    }

    @PostMapping("/{id}/check")
    public Payment check(@RequestHeader("X-Api-Key") String key,@PathVariable String id)
    {
        return service.reconcile(merchants.authenticated(key).id,id);
    }
}




























