
package com.cfs.flowpay.analytics;

import com.cfs.flowpay.merchant.Merchant;
import com.cfs.flowpay.merchant.MerchantService;

import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.List;


@RestController
@RequestMapping("/api/analytics")
public class AnalyticsController {

    private final AnalyticsService analyticsService;
    private final MerchantService merchantService;

    public AnalyticsController(
            AnalyticsService analyticsService,
            MerchantService merchantService
    ) {
        this.analyticsService = analyticsService;
        this.merchantService = merchantService;
    }

    @GetMapping("/overview")
    public AnalyticsResponse overview(
            @RequestHeader("X-Api-Key") String apiKey
    ) {

        Merchant merchant = merchantService.authenticated(apiKey);

        return analyticsService.overview(merchant);
    }


    @GetMapping("/daily")
    public List<DailyAnalyticsResponse> dailyTrends(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to
    ) {

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        if (to.isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new IllegalArgumentException(
                    "To date cannot be in the future"
            );
        }

        if (from.plusDays(366).isBefore(to)) {
            throw new IllegalArgumentException(
                    "Date range cannot exceed 366 days"
            );
        }

        Merchant merchant = merchantService.authenticated(apiKey);

        return analyticsService.dailyTrends(merchant, from, to);
    }

    @GetMapping("/payment-methods")
    public List<PaymentMethodResponse> paymentMethodBreakdown(
            @RequestHeader("X-Api-Key") String apiKey,
            @RequestParam LocalDate from,
            @RequestParam LocalDate to
    ) {

        if (from.isAfter(to)) {
            throw new IllegalArgumentException(
                    "From date cannot be after to date"
            );
        }

        if (to.isAfter(LocalDate.now(ZoneOffset.UTC))) {
            throw new IllegalArgumentException(
                    "To date cannot be in the future"
            );
        }

        if (from.plusDays(366).isBefore(to)) {
            throw new IllegalArgumentException(
                    "Date range cannot exceed 366 days"
            );
        }

        Merchant merchant = merchantService.authenticated(apiKey);

        return analyticsService.paymentMethodBreakdown(
                merchant, from, to
        );
    }

}
