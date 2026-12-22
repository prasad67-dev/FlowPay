package com.cfs.flowpay.webhook;

import java.util.List;


import com.cfs.flowpay.merchant.MerchantDtos;
import com.cfs.flowpay.merchant.MerchantService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/webhooks")
public class WebhookController {
    private final WebhookService service;
    private final MerchantService merchants;

    public WebhookController(WebhookService s, MerchantService m) {
        service = s;
        merchants = m;
    }

    @GetMapping
    public List<Webhook> list(@RequestHeader("X-Api-Key") String k) {
        return service.list(merchants.authenticated(k).id);
    }

    @PostMapping("/{id}/retry")
    public Webhook retry(@RequestHeader("X-Api-Key") String k, @PathVariable String id) {
        return service.retry(merchants.authenticated(k).id, id);
    }

    @GetMapping("/config")
    public MerchantDtos.WebhookConfig getConfig(
            @RequestHeader("X-Api-Key") String key
    ) {
        String merchantId = merchants.authenticated(key).id;

        return merchants.getWebhookConfig(merchantId);
    }

    @PutMapping("/config")
    public MerchantDtos.WebhookConfig updateConfig(
            @RequestHeader("X-Api-Key") String key,
            @Valid @RequestBody MerchantDtos.WebhookConfigUpdate request
    ) {
        String merchantId = merchants.authenticated(key).id;

        return merchants.updateWebhookConfig(merchantId, request);
    }
    @PostMapping("/secret/rotate")
    public MerchantDtos.WebhookSecretResponse rotateSecret(
            @RequestHeader("X-Api-Key") String key
    ) {
        String merchantId = merchants.authenticated(key).id;

        return merchants.rotateWebhookSecret(merchantId);
    }

}