package com.cfs.flowpay.transaction;

import com.cfs.flowpay.merchant.MerchantService;
import com.cfs.flowpay.payment.Payment;
import com.cfs.flowpay.payment.PaymentService;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/transactions")
public class TransactionController {

    private final TransactionService service;

    private final MerchantService merchants;

    private final PaymentService payments;

    public TransactionController(TransactionService service, MerchantService merchants, PaymentService payments) {
        this.service = service;
        this.merchants = merchants;
        this.payments = payments;
    }

    @GetMapping
    public List<Payment> list(@RequestHeader("X-Api-Key") String key, @RequestParam(required = false) String status,
                              @RequestParam(required = false) LocalDate from, @RequestParam(required = false) LocalDate to)
    {
        return service.list(merchants.authenticated(key).id,status,from,to);
    }

    @GetMapping("/ledger")
    public List<LedgerEntry> ledger(@RequestHeader("X-Api-Key") String key){
        return service.ledger(merchants.authenticated(key).id);
    }

    @GetMapping("/{id}")
    public Payment details(@RequestHeader("X-Api-Key") String key,@PathVariable String id){
        return payments.get(merchants.authenticated(key).id,id);
    }
}




















