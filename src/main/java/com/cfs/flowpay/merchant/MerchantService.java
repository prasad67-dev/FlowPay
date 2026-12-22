package com.cfs.flowpay.merchant;

import com.cfs.flowpay.audit.AuditLogService;
import com.cfs.flowpay.common.ApiException;
import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.common.SecretGenerator;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;

import java.net.URI;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.Set;

@Service
public class MerchantService {

    private final MerchantRepository repo;

    private final Set<String> allowedHost;

    private final AuditLogService audit;

    public MerchantService(
            MerchantRepository repo,
            @Value("${app.webhook-hosts}") String hosts,
            AuditLogService audit
    ) {
        this.repo = repo;

        this.allowedHost = Arrays.stream(hosts.split(","))
                .map(String::trim)
                .map(String::toLowerCase)
                .filter(host -> !host.isBlank())
                .collect(java.util.stream.Collectors.toUnmodifiableSet());

        this.audit = audit;
    }

    public static String hash(String value){
        try{
            return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(value.getBytes(StandardCharsets.UTF_8)));
        }
        catch(NoSuchAlgorithmException e){
            throw new IllegalStateException(e);

        }
    }

    @Transactional
    public MerchantDtos.Registered registered(MerchantDtos.Register r) {

        Merchant m = new Merchant();

        m.id = Ids.next("mer");
        m.name = r.name();
        m.email = r.email();

        // Generate original API key
        String key = SecretGenerator.generate("fp_live");

        // Store only the hashed API key
        m.apiKeyHash = hash(key);

        // Generate webhook secret
        m.webhookSecret = SecretGenerator.generate("whsec");

        // Save merchant
        repo.save(m);

        audit.record(
                m.id,
                "MERCHANT_REGISTERED",
                m.id,
                "Merchant registered"
        );

        // Return original API key, NOT hashed API key
        return new MerchantDtos.Registered(
                m,
                key,
                m.webhookSecret
        );
    }

    public Merchant authenticated(String key) {

        if (key == null || key.isBlank()) {
            throw ApiException.unauthorized();
        }

        Merchant merchant = repo.findByApiKeyHash(hash(key))
                .orElseThrow(ApiException::unauthorized);

        if (merchant.apiKeyRevoked) {
            throw ApiException.unauthorized();
        }

        return merchant;
    }

    public Merchant lock(String id){
        return repo.lockById(id).orElseThrow(ApiException::missing);
    }

    @Transactional
    public Merchant update(String id,MerchantDtos.Update r){
        Merchant m=lock(id);
        validate(r.webhookUrl());
        m.name=r.name();
        m.email=r.email();
        m.webhookUrl=r.webhookUrl();
        audit.record(
                m.id,
                "MERCHANT_UPDATED",
                m.id,
                "Merchant profile updated"
        );
        return m;
    }


    @Transactional
    public ApiKeyResponse rotateApiKey(String merchantId) {

        Merchant merchant = lock(merchantId);

        String newKey = SecretGenerator.generate("fp_live");

        merchant.apiKeyHash = hash(newKey);

        // Ensure the new key is active
        merchant.apiKeyRevoked = false;

        audit.record(
                merchant.id,
                "API_KEY_ROTATED",
                merchant.id,
                "Merchant API key rotated"
        );

        return new ApiKeyResponse(
                newKey,
                "API key rotated successfully"
        );
    }


    @Transactional
    public ApiKeyResponse revokeApiKey(String merchantId) {

        Merchant merchant = lock(merchantId);

        if (merchant.apiKeyRevoked) {
            throw ApiException.bad("API key is already revoked");
        }

        merchant.apiKeyRevoked = true;

        audit.record(
                merchant.id,
                "API_KEY_REVOKED",
                merchant.id,
                "Merchant API key revoked"
        );

        return new ApiKeyResponse(
                null,
                "API key revoked successfully"
        );
    }

    public MerchantDtos.WebhookConfig getWebhookConfig(String merchantId) {

        Merchant merchant = repo.findById(merchantId)
                .orElseThrow(ApiException::missing);

        boolean configured = merchant.webhookUrl != null
                && !merchant.webhookUrl.isBlank();

        return new MerchantDtos.WebhookConfig(
                merchant.webhookUrl,
                configured
        );
    }

    @Transactional
    public MerchantDtos.WebhookConfig updateWebhookConfig(
            String merchantId,
            MerchantDtos.WebhookConfigUpdate request
    ) {
        Merchant merchant = lock(merchantId);

        validate(request.webhookUrl());

        merchant.webhookUrl = request.webhookUrl();

        audit.record(
                merchant.id,
                "WEBHOOK_CONFIG_UPDATED",
                merchant.id,
                "Webhook URL configuration updated"
        );

        boolean configured = merchant.webhookUrl != null
                && !merchant.webhookUrl.isBlank();

        return new MerchantDtos.WebhookConfig(
                merchant.webhookUrl,
                configured
        );
    }

    @Transactional
    public MerchantDtos.WebhookSecretResponse rotateWebhookSecret(
            String merchantId
    ) {
        Merchant merchant = lock(merchantId);

        String newSecret = SecretGenerator.generate("whsec");

        merchant.webhookSecret = newSecret;

        audit.record(
                merchant.id,
                "WEBHOOK_SECRET_ROTATED",
                merchant.id,
                "Webhook signing secret rotated"
        );

        return new MerchantDtos.WebhookSecretResponse(
                newSecret,
                "Webhook signing secret rotated successfully"
        );
    }





    public void validate(String value) {

        if (value == null || value.isBlank()) {
            return;
        }

        try {
            URI uri = URI.create(value.trim());

            String scheme = uri.getScheme();
            String host = uri.getHost();

            if (scheme == null || !scheme.equalsIgnoreCase("https")) {
                throw ApiException.bad("Webhook URL must use HTTPS");
            }

            if (host == null) {
                throw ApiException.bad("Invalid webhook URL hostname");
            }

            if (!allowedHost.contains(host.toLowerCase())) {
                throw ApiException.bad("Webhook hostname is not approved: " + host);
            }

            if (uri.getUserInfo() != null || uri.getFragment() != null) {
                throw ApiException.bad("Webhook URL contains unsupported components");
            }

        } catch (IllegalArgumentException e) {
            throw ApiException.bad("Invalid webhook URL format");
        }
    }


}
