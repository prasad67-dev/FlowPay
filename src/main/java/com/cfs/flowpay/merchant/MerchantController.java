package com.cfs.flowpay.merchant;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/merchants")
public class MerchantController {

    private final MerchantService service;

    public MerchantController(MerchantService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public MerchantDtos.Registered register(@Valid @RequestBody MerchantDtos.Register r){

        return service.registered(r);
    }

    @GetMapping("/me")
    public Merchant me(@RequestHeader("X-Api-Key") String key){
        return service.authenticated(key);
    }

    @PutMapping("/me")
    public Merchant update(@RequestHeader("X-Api-Key") String key, @Valid @RequestBody MerchantDtos.Update r){
        return service.update(service.authenticated(key).id,r);
    }


    @PostMapping("/me/api-key/rotate")
    public ApiKeyResponse rotateApiKey(
            @RequestHeader("X-Api-Key") String key
    ) {

        Merchant merchant = service.authenticated(key);

        return service.rotateApiKey(merchant.id);
    }

    @PostMapping("/me/api-key/revoke")
    public ApiKeyResponse revokeApiKey(
            @RequestHeader("X-Api-Key") String key
    ) {

        Merchant merchant = service.authenticated(key);

        return service.revokeApiKey(merchant.id);
    }

}
