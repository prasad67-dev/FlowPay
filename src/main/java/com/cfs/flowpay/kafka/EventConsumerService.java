package com.cfs.flowpay.kafka;

import com.cfs.flowpay.common.Ids;
import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantRepository;
import com.cfs.flowpay.webhook.Webhook;
import com.cfs.flowpay.webhook.WebhookRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class EventConsumerService {

    private final EventRepository events;
    private final WebhookRepository webhooks;
    private final MerchantRepository merchants;

    public EventConsumerService(EventRepository events, WebhookRepository webhooks, MerchantRepository merchants) {
        this.events = events;
        this.webhooks = webhooks;
        this.merchants = merchants;
    }

    @Transactional
    public void consume(String id)
    {
        Event e=events.lockById(id).orElseThrow();
        if(e.consumedAt!=null) return;;
        Merchant m=merchants.findById(e.merchantId).orElseThrow();
        Webhook w=new Webhook();
        w.id= Ids.next("wh");
        w.eventId=e.id;
        w.merchantId=m.id;
        w.url=m.webhookUrl;
        if(w.url ==  null || w.url.isBlank())
        {
            w.status="SKIPPED";
            w.lastError="No Webhook Url configured";
        }
        webhooks.save(w);
        e.consumedAt= Instant.now();

    }
}






















